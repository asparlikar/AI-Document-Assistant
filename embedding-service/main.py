
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer

app = FastAPI(title="Document Embedding Service")

# Load model once when service starts
model = SentenceTransformer(
    "sentence-transformers/all-MiniLM-L6-v2",
    device="cpu"
)

# Existing single-text request
class EmbeddingRequest(BaseModel):
    text: str

class EmbeddingResponse(BaseModel):
    embedding: list[float]
    dimensions: int

# New batch request
class BatchEmbeddingRequest(BaseModel):
    texts: list[str]

class BatchEmbeddingResponse(BaseModel):
    embeddings: list[list[float]]
    dimensions: int
    count: int


@app.get("/")
def root():
    return {"message": "Embedding Service Running"}


@app.get("/health")
def health():
    return {"status": "running"}


# Existing endpoint - keep it for compatibility
@app.post("/embed", response_model=EmbeddingResponse)
def generate_embedding(request: EmbeddingRequest):

    if not request.text.strip():
        raise HTTPException(status_code=400, detail="Text cannot be empty")

    vector = model.encode(request.text)

    return EmbeddingResponse(
        embedding=vector.tolist(),
        dimensions=len(vector)
    )


# New endpoint - batch embedding
@app.post("/embed/batch", response_model=BatchEmbeddingResponse)
def generate_batch_embeddings(request: BatchEmbeddingRequest):

    if not request.texts:
        raise HTTPException(status_code=400, detail="Text list cannot be empty")

    if any(not text.strip() for text in request.texts):
        raise HTTPException(status_code=400, detail="Text cannot be empty")

    vectors = model.encode(
        request.texts,
        batch_size=16,
        convert_to_numpy=True,
        show_progress_bar=False
    )

    embeddings = vectors.tolist()

    return BatchEmbeddingResponse(
        embeddings=embeddings,
        dimensions=len(embeddings[0]),
        count=len(embeddings)
    )

@app.get("/test123")
def test123():
    return {"message": "hello"}
