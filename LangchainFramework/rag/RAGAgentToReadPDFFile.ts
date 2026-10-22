import { PDFLoader } from "@langchain/community/document_loaders/fs/pdf";
import { RecursiveCharacterTextSplitter } from "@langchain/textsplitters";
import { ChatOllama, OllamaEmbeddings } from "@langchain/ollama";
import { MemoryVectorStore } from "@langchain/classic/vectorstores/memory";
import "dotenv/config";
import { createAgent, dynamicSystemPromptMiddleware } from "langchain";

const pdfPaths = [
  "/Users/debkaransinghania/Downloads/ProjectDocs/nke-10k-2023.pdf",
  "/Users/debkaransinghania/Downloads/ProjectDocs/Nike-Inc-2025_10K.pdf",
  "/Users/debkaransinghania/Downloads/ProjectDocs/nike-growth-story.pdf",
];

const allDocs = [];
for (const pdfPath of pdfPaths) {
  const loader = new PDFLoader(pdfPath);
  const docs = await loader.load();
  allDocs.push(...docs);
}

const textSplitter = new RecursiveCharacterTextSplitter({
  chunkSize: 1000,
  chunkOverlap: 200,
});

const allSplits = await textSplitter.splitDocuments(allDocs);
console.log(allSplits.length);

const embeddings = new OllamaEmbeddings({
  model: "qwen3-embedding:0.6b",
  baseUrl: "http://127.0.0.1:11434",
});

for (let i = 0; i < allSplits.length; i++) {
  const chunk = allSplits[i].pageContent;

  console.log(
    `Embedding chunk ${i + 1}/${allSplits.length}, characters: ${chunk.length}`,
  );

  try {
    await embeddings.embedQuery(chunk);
  } catch (error) {
    console.error(`Failed at chunk ${i + 1}`);
    console.error("Chunk length:", chunk.length);
    console.error("Chunk preview:", chunk.slice(0, 200));
    throw error;
  }
}

console.log("Starting vector store creation");
const vectorStore = new MemoryVectorStore(embeddings);
console.time("Add documents to vector store");
const batchSize = 10;

console.time("Total indexing");

for (let i = 0; i < allSplits.length; i += batchSize) {
  const batch = allSplits.slice(i, i + batchSize);

  console.log(
    `Indexing chunks ${i + 1}-${Math.min(i + batchSize, allSplits.length)} of ${allSplits.length}`,
  );

  try {
    await vectorStore.addDocuments(batch);
  } catch (error) {
    console.error(`Indexing failed at chunk ${i + 1}`);
    console.error(error);
    throw error;
  }
}

console.timeEnd("Total indexing");
console.log("Vector store ready");
console.timeEnd("Add documents to vector store");

// const result1 = await vectorStore.similaritySearch(
//   "When was Nike incorporated?",
// );

// console.log(result1);

const ragMiddleware = dynamicSystemPromptMiddleware(async (state) => {
  const userMessage = state.messages[0].content;
  const query = typeof userMessage === "string" ? userMessage : "";
  //Retrieval happens
  console.log("Vector store ready");

  console.time("Similarity search");
  const retrievedDocs = await vectorStore.similaritySearch(query, 2);
  const docsContent = retrievedDocs.map((doc) => doc.pageContent).join("\n\n");

  console.timeEnd("Similarity search");

  console.log("Retrieved documents:", retrievedDocs.length);
  //Augmented happens
  return `You are a helpful assistant. Use the following context from the document to answer the user's question:\n\n${docsContent}`;
});

const model = new ChatOllama({
  model: "qwen3:4b",
  temperature: 0,
});

const agent = createAgent({
  model: model,
  tools: [],
  middleware: [ragMiddleware],
});

//Generation happens
console.time("Agent response");
// const result = await agent.invoke({
//   messages: [
//     {
//       role: "user",
//       content:
//         // "What was Nike revenue in 2023 & 2025 and from which town Nike has grown into world famous footwear?",
//         "As of May 31, 2023, How many million shares the company has purchased?",
//     },
//   ],
// });
// const retriever = vectorStore.asRetriever({
//   searchType: "mmr",
//   searchKwargs: {
//     fetchK: 1,
//   },
// });

// console.log(retriever);
console.timeEnd("Agent response");
// console.log(result);

export const graph = agent;
