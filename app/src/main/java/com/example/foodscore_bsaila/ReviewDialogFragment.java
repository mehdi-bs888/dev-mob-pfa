package com.example.foodscore_bsaila;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ReviewDialogFragment extends DialogFragment {
    private static final String TAG = "PhotoUpload";
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int CAMERA_PERMISSION_REQUEST = 100;
    private static final int STORAGE_PERMISSION_REQUEST = 101;

    private EditText reviewEditText;
    private RatingBar ratingBar;
    private ImageView photoImageView;
    private MaterialButton submitButton;
    private MaterialButton cancelButton;
    private MaterialButton cameraButton;
    private MaterialButton galleryButton;
    private ReviewSubmitCallback callback;
    private String placeId;
    private Bitmap selectedPhotoBitmap;
    private String currentPhotoPath;

    public interface ReviewSubmitCallback {
        void onReviewSubmitted(UserReview review);
    }

    public static ReviewDialogFragment newInstance(String placeId, ReviewSubmitCallback callback) {
        ReviewDialogFragment fragment = new ReviewDialogFragment();
        Bundle args = new Bundle();
        args.putString("place_id", placeId);
        fragment.setArguments(args);
        fragment.callback = callback;
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (callback == null && context instanceof ReviewSubmitCallback) {
            callback = (ReviewSubmitCallback) context;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            placeId = getArguments().getString("place_id");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_review, container, false);

        reviewEditText = view.findViewById(R.id.dialog_review_text);
        ratingBar = view.findViewById(R.id.dialog_rating);
        photoImageView = view.findViewById(R.id.dialog_photo_preview);
        submitButton = view.findViewById(R.id.dialog_submit_button);
        cancelButton = view.findViewById(R.id.dialog_cancel_button);
        cameraButton = view.findViewById(R.id.dialog_camera_button);
        galleryButton = view.findViewById(R.id.dialog_gallery_button);

        ratingBar.setRating(4.0f);


        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    (int)(getResources().getDisplayMetrics().widthPixels * 0.95),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        cameraButton.setOnClickListener(v -> openCamera());
        galleryButton.setOnClickListener(v -> openGallery());
        submitButton.setOnClickListener(v -> submitReview());
        cancelButton.setOnClickListener(v -> dismiss());

        return view;
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
        }
    }

    private void launchCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Log.e(TAG, "Error creating image file", ex);
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(requireContext(),
                        "com.example.foodscore_bsaila.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void openGallery() {
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) 
                ? Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(requireActivity(), permission)
                == PackageManager.PERMISSION_GRANTED) {
            launchGallery();
        } else {
            requestPermissions(new String[]{permission}, STORAGE_PERMISSION_REQUEST);
        }
    }

    private void launchGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else if (requestCode == STORAGE_PERMISSION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            launchGallery();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != android.app.Activity.RESULT_OK) return;

         if (requestCode == REQUEST_IMAGE_CAPTURE) {
             if (currentPhotoPath != null) {
                 selectedPhotoBitmap = BitmapFactory.decodeFile(currentPhotoPath);
                 updatePhotoPreview();
                 // Photo already saved locally at currentPhotoPath
                 Log.d(TAG, "Photo saved locally at: " + currentPhotoPath);
             }
         } else if (requestCode == REQUEST_IMAGE_PICK && data != null) {
             Uri selectedImage = data.getData();
             if (selectedImage != null) {
                 try {
                     InputStream inputStream = requireActivity().getContentResolver().openInputStream(selectedImage);
                     selectedPhotoBitmap = BitmapFactory.decodeStream(inputStream);
                     updatePhotoPreview();
                     // Save picked photo locally to app directory
                     saveBitmapLocally(selectedPhotoBitmap);
                 } catch (IOException e) {
                     Toast.makeText(getContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
                 }
             }
         }
    }

    private void saveBitmapLocally(Bitmap bitmap) {
        try {
            File photoFile = createImageFile();
            FileOutputStream out = new FileOutputStream(photoFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();
            Log.d(TAG, "Gallery photo saved locally at: " + currentPhotoPath);
        } catch (IOException e) {
            Log.e(TAG, "Error saving bitmap locally", e);
        }
    }

    private void updatePhotoPreview() {
        if (selectedPhotoBitmap != null) {
            photoImageView.setImageBitmap(selectedPhotoBitmap);
            photoImageView.setVisibility(View.VISIBLE);
            View photoPlaceholder = getView() != null ? getView().findViewById(R.id.photo_placeholder) : null;
            if (photoPlaceholder != null) photoPlaceholder.setVisibility(View.GONE);
        }
    }

     private void submitReview() {
         String reviewText = reviewEditText.getText().toString().trim();
         float rating = ratingBar.getRating();

         if (reviewText.isEmpty()) {
             Toast.makeText(getContext(), "Please write a review", Toast.LENGTH_SHORT).show();
             return;
         }

         if (placeId == null || placeId.isEmpty()) {
             Toast.makeText(getContext(), "Error: Missing place ID", Toast.LENGTH_SHORT).show();
             return;
         }

         FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
         if (user == null) {
             Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
             return;
         }

         submitButton.setEnabled(false);
         submitButton.setText("Submitting...");

         // Save review with local photo path
         saveReviewToFirestore(user, reviewText, rating, currentPhotoPath);
     }



     private void saveReviewToFirestore(FirebaseUser user, String reviewText, float rating, String photoPath) {
         FirebaseFirestore db = FirebaseFirestore.getInstance();

         Map<String, Object> reviewData = new HashMap<>();
         reviewData.put("placeId", placeId);
         reviewData.put("userId", user.getUid());
         reviewData.put("userName", user.getDisplayName() != null ? user.getDisplayName() : "Anonymous");
         reviewData.put("userEmail", user.getEmail());
         reviewData.put("text", reviewText);
         reviewData.put("rating", rating);
         // Store local file path (photos saved on device)
         reviewData.put("photoPath", photoPath);
         reviewData.put("timestamp", System.currentTimeMillis());

         db.collection("reviews")
                 .add(reviewData)
                 .addOnSuccessListener(documentReference -> {
                     UserReview review = new UserReview(placeId, user.getUid(), (String)reviewData.get("userName"), user.getEmail(), reviewText, rating, photoPath);
                     review.setId(documentReference.getId());
                     if (callback != null) callback.onReviewSubmitted(review);
                     Toast.makeText(getContext(), "Review submitted successfully!", Toast.LENGTH_SHORT).show();
                     dismiss();
                 })
                 .addOnFailureListener(e -> handleFailure("Failed to save review: " + e.getMessage()));
     }

    private void handleFailure(String message) {
        if (getContext() != null) Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
        submitButton.setEnabled(true);
        submitButton.setText("✓ Submit");
    }
}
