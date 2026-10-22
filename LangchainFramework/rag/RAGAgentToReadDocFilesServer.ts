import { PDFLoader } from "@langchain/community/document_loaders/fs/pdf";
import { RecursiveCharacterTextSplitter } from "@langchain/textsplitters";
import { ChatOllama, OllamaEmbeddings } from "@langchain/ollama";
import { MemoryVectorStore } from "@langchain/classic/vectorstores/memory";
import "dotenv/config";
import { createAgent, dynamicSystemPromptMiddleware } from "langchain";
import { DocxLoader } from "@langchain/community/document_loaders/fs/docx";

const loader = new DocxLoader(
  "/Users/debkaransinghania/Downloads/ProjectDocs/nike-growth-story.docx",
);
const docs = await loader.load();
console.log(docs.length);

const textSplitter = new RecursiveCharacterTextSplitter({
  chunkSize: 1000,
  chunkOverlap: 200,
});

const allSplits = await textSplitter.splitDocuments(docs);
console.log(allSplits.length);

const embeddings = new OllamaEmbeddings({
  model: "qwen3-embedding:0.6b",
});

const vectorStore = new MemoryVectorStore(embeddings);
await vectorStore.addDocuments(allSplits);

const ragMiddleware = dynamicSystemPromptMiddleware(async (state) => {
  const userMessage = state.messages[0].content;
  const query = typeof userMessage === "string" ? userMessage : "";
  //Retrieval happens
  const retrievedDocs = await vectorStore.similaritySearch(query, 2);
  const docsContent = retrievedDocs.map((doc) => doc.pageContent).join("\n\n");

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
// const result = await agent.invoke({
//   messages: [
//     {
//       role: "user",
//       content:
//         // "What was Nike revenue in 2023 & 2025 and from which town Nike has grown into world famous footwear?",
//         "What are key highlights of Nike growth story?",
//     },
//   ],
// });

// console.log(result);

export const graph = agent;
