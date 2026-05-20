package com.example.foodscore_bsaila;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import java.io.File;

/**
 * Utility class to manage photo storage and retrieval from local device storage
 */
public class PhotoManager {
    private static final String TAG = "PhotoManager";

    /**
     * Load a photo from local storage given its file path
     * @param photoPath The file path of the photo
     * @return Bitmap of the photo, or null if not found or error occurred
     */
    public static Bitmap loadPhotoFromLocalStorage(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) {
            Log.w(TAG, "Photo path is null or empty");
            return null;
        }

        try {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(photoPath);
                Log.d(TAG, "Successfully loaded photo from: " + photoPath);
                return bitmap;
            } else {
                Log.w(TAG, "Photo file not found at: " + photoPath);
                return null;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading photo from " + photoPath, e);
            return null;
        }
    }

    /**
     * Check if a photo exists at the given path
     * @param photoPath The file path to check
     * @return true if file exists, false otherwise
     */
    public static boolean photoExists(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) {
            return false;
        }
        return new File(photoPath).exists();
    }

    /**
     * Delete a photo from local storage
     * @param photoPath The file path of the photo to delete
     * @return true if deleted successfully, false otherwise
     */
    public static boolean deletePhoto(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) {
            return false;
        }

        try {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                boolean deleted = photoFile.delete();
                if (deleted) {
                    Log.d(TAG, "Photo deleted: " + photoPath);
                } else {
                    Log.w(TAG, "Failed to delete photo: " + photoPath);
                }
                return deleted;
            }
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Error deleting photo: " + photoPath, e);
            return false;
        }
    }

    /**
     * Get the file size of a photo
     * @param photoPath The file path of the photo
     * @return Size in bytes, or -1 if file not found
     */
    public static long getPhotoSize(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) {
            return -1;
        }

        try {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                return photoFile.length();
            }
            return -1;
        } catch (Exception e) {
            Log.e(TAG, "Error getting photo size: " + photoPath, e);
            return -1;
        }
    }
}

