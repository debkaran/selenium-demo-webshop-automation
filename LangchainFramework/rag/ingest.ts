import path from "node:path";
import { PDFLoader } from "@langchain/community/document_loaders/fs/pdf";
import { RecursiveCharacterTextSplitter } from "@langchain/textsplitters";
import { OllamaEmbeddings } from "@langchain/ollama";
import { HNSWLib } from "@langchain/community/vectorstores/hnswlib";

const pdfPaths = [
  // "/Users/debkaransinghania/Downloads/ProjectDocs/nke-10k-2023.pdf",
  // "/Users/debkaransinghania/Downloads/ProjectDocs/Nike-Inc-2025_10K.pdf",
  // "/Users/debkaransinghania/Downloads/ProjectDocs/nike-growth-story.pdf",
  "/Users/debkaransinghania/my_personal_doc/SmartCircuit Contract Module_Operating Manual v2.0(1).pdf",
];

const INDEX_DIR = path.resolve("./vector_index");

async function ingestDocuments() {
  console.time("Total ingestion");

  // 1. Load the PDFs
  console.time("PDF loading");

  const allDocs = [];

  for (const pdfPath of pdfPaths) {
    console.log(`Loading: ${path.basename(pdfPath)}`);

    const loader = new PDFLoader(pdfPath);
    const docs = await loader.load();

    allDocs.push(...docs);
    console.log(`Loaded ${docs.length} pages`);
  }

  console.timeEnd("PDF loading");

  // 2. Split documents into chunks
  const textSplitter = new RecursiveCharacterTextSplitter({
    chunkSize: 1000,
    chunkOverlap: 200,
  });

  const allSplits = await textSplitter.splitDocuments(allDocs);

  console.log("Total pages:", allDocs.length);
  console.log("Total chunks:", allSplits.length);

  if (allSplits.length === 0) {
    throw new Error("No document chunks were created.");
  }

  // 3. Configure embeddings
  const embeddings = new OllamaEmbeddings({
    model: "qwen3-embedding:0.6b",
    baseUrl: "http://127.0.0.1:11434",
    maxConcurrency: 1,
    maxRetries: 2,
  });

  // 4. Embed and create the vector index
  console.time("Index creation");

  const batchSize = 10;
  const vectorStore = new HNSWLib(embeddings, { space: "cosine" });

  for (let i = 0; i < allSplits.length; i += batchSize) {
    const batch = allSplits.slice(i, i + batchSize);

    console.log(
      `Indexing chunks ${i + 1}-${Math.min(
        i + batchSize,
        allSplits.length,
      )} of ${allSplits.length}`,
    );

    try {
      await vectorStore.addDocuments(batch);
    } catch (error) {
      console.error(`Failed while indexing batch starting at chunk ${i + 1}`);
      console.error(error);
      throw error;
    }
  }

  console.timeEnd("Index creation");

  // 5. Save the index to disk
  await vectorStore.save(INDEX_DIR);

  console.log("Index saved to:", INDEX_DIR);

  console.timeEnd("Total ingestion");
}
ingestDocuments().catch((error) => {
  console.error("Document ingestion failed:", error);
  process.exitCode = 1;
});
