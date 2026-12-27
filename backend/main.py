from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
import httpx
import uvicorn
import json

app = FastAPI()


@app.get("/health")
async def health():
    return {"status": "ok"}

# Ollama local address
OLLAMA_BASE_URL = "http://127.0.0.1:11434"
OLLAMA_API_URL = f"{OLLAMA_BASE_URL}/api/generate"

class ChatRequest(BaseModel):
    prompt: str
    rag_context: str = Field(default="", alias="rag_context")
    model: str = "llama2"
    stream: bool = False

    class Config:
        populate_by_name = True

@app.post("/api/generate")
async def generate_response(request: ChatRequest):
    print(f"\n--- AI Bridge: Request Received ---")
    print(f"Model requested: {request.model}")
    print(f"Prompt: {request.prompt[:100]}...")

    # 1. Check if Ollama is running
    target_model = request.model
    async with httpx.AsyncClient() as client:
        try:
            tags_resp = await client.get(f"{OLLAMA_BASE_URL}/api/tags", timeout=10.0)
            if tags_resp.status_code == 200:
                available = [m["name"] for m in tags_resp.json().get("models", [])]
                print(f"Available models: {available}")
                if target_model not in available and f"{target_model}:latest" not in available:
                    if available:
                        print(f"Fallback: '{target_model}' not found, using '{available[0]}'")
                        target_model = available[0]
                    else:
                        return {"response": "ERROR: No models available in Ollama. Please pull a model first (e.g., ollama pull llama2)", "done": True}
            else:
                print(f"Ollama tags check failed with status {tags_resp.status_code}")
                return {"response": f"ERROR: Ollama returned status {tags_resp.status_code}. Check if Ollama is running.", "done": True}
        except httpx.ConnectError:
            print(f"ERROR: Cannot connect to Ollama at {OLLAMA_BASE_URL}")
            return {"response": f"ERROR: Cannot connect to Ollama server at {OLLAMA_BASE_URL}. Make sure Ollama is running with: ollama serve", "done": True}
        except Exception as e:
            print(f"ERROR: Could not check models: {e}")
            return {"response": f"ERROR: {str(e)}", "done": True}

    # 2. Strong System Prompt for RAG
    system_instr = (
        "You are the FoodScore AI assistant. You help users find and choose the best restaurants near them.\n"
        "CRITICAL INSTRUCTION: Use the 'NEARBY RESTAURANTS DATA' provided below to answer. "
        "This data contains the user's current GPS location and a list of real restaurants nearby with their ratings, reviews, and distances.\n"
        "If the user asks 'where am I' or 'what's near me', use the coordinates and the list provided. "
        "Always mention specific restaurant names, their ratings (out of 5), and how far away they are. "
        "Be concise, friendly, and helpful."
    )

    full_prompt = f"{system_instr}\n\n"
    if request.rag_context:
        full_prompt += f"NEARBY RESTAURANTS DATA:\n{request.rag_context}\n\n"
    else:
        full_prompt += "CONTEXT: No restaurant data was provided. Advise the user to perform a search on the home screen first.\n\n"

    full_prompt += f"USER QUESTION: {request.prompt}"

    payload = {
        "model": target_model,
        "prompt": full_prompt,
        "stream": False
    }

    async with httpx.AsyncClient() as client:
        try:
            print(f"Forwarding to Ollama ({target_model})...")
            response = await client.post(OLLAMA_API_URL, json=payload, timeout=120.0)
            print(f"Ollama response status: {response.status_code}")

            if response.status_code == 200:
                return response.json()
            else:
                error_detail = response.text if response.text else f"Status {response.status_code}"
                print(f"Ollama error: {error_detail}")
                return {"response": f"AI Engine error ({response.status_code}): {error_detail[:200]}", "done": True}
        except httpx.TimeoutException:
            print(f"ERROR: Ollama request timeout")
            return {"response": "ERROR: AI Engine timeout. The server took too long to respond. Try again.", "done": True}
        except Exception as e:
            print(f"ERROR: Server connection error: {str(e)}")
            return {"response": f"Server connection error: {str(e)}", "done": True}

if __name__ == "__main__":
    print("FoodScore AI Bridge running on http://0.0.0.0:8000")
    uvicorn.run(app, host="0.0.0.0", port=8000)
