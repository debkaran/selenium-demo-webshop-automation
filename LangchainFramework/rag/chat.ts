import path from "node:path";
import { access } from "node:fs/promises";
import { HNSWLib } from "@langchain/community/vectorstores/hnswlib";
import { OllamaEmbeddings, ChatOllama } from "@langchain/ollama";
import { createAgent, dynamicSystemPromptMiddleware } from "langchain";

const INDEX_DIR = path.resolve("./rag/vector_index");

async function createGraph() {
  // 1. Check that the saved index exists
  try {
    await access(path.join(INDEX_DIR, "hnswlib.index"));
  } catch {
    throw new Error("Vector index not found. Run ingest.ts first.");
  }

  // 2. Load the existing index
  const embeddings = new OllamaEmbeddings({
    model: "qwen3-embedding:0.6b",
    baseUrl: "http://127.0.0.1:11434",
    maxConcurrency: 2,
    maxRetries: 2,
  });

  console.time("Load vector index");
  const vectorStore = await HNSWLib.load(INDEX_DIR, embeddings);
  console.timeEnd("Load vector index");

  // 3. Retrieve context for the latest user question
  const ragMiddleware = dynamicSystemPromptMiddleware(async (state) => {
    console.log("RAG middleware invoked");
    console.log("Messages received:", state.messages.length);
    const lastUserMessage = [...state.messages]
      .reverse()
      .find((message) => message.getType() === "human");
    const content = lastUserMessage?.content;
    console.log("Latest human message:", content);

    const query =
      typeof content === "string"
        ? content
        : Array.isArray(content)
          ? content
              .filter(
                (block): block is { type: "text"; text: string } =>
                  typeof block === "object" &&
                  block !== null &&
                  "type" in block &&
                  block.type === "text" &&
                  "text" in block &&
                  typeof block.text === "string",
              )
              .map((block) => block.text)
              .join("\n")
          : "";

    if (!query.trim()) {
      console.log("Query is empty; skipping retrieval");
      return "You are a helpful assistant.";
    }

    console.time("Retrieval");

    const retrievedDocs = await vectorStore.similaritySearch(query, 4);

    console.timeEnd("Retrieval");

    console.log("RAG middleware called");
    console.log("User query:", query);
    console.log(
      "Retrieved sources:",
      retrievedDocs.map((doc) => doc.metadata.source),
    );

    console.log("Retrieved chunks:", retrievedDocs.length);

    const docsContent = retrievedDocs
      .map((doc, index) => {
        const source = doc.metadata.source ?? "Unknown source";
        const page =
          doc.metadata.loc?.pageNumber ??
          doc.metadata.pageNumber ??
          "Unknown page";

        return [
          `Document ${index + 1}`,
          `Source: ${source}`,
          `Page: ${page}`,
          doc.pageContent,
        ].join("\n");
      })
      .join("\n\n---\n\n");

    return `You are a helpful assistant answering questions about the supplied documents.

Rules:
- Answer using the retrieved context.
- Do not invent facts or numbers.
- If the context does not contain the answer, say that you could not find sufficient information.
- Preserve the dates and units given in the documents.
- When possible, identify the source document and page.

Retrieved context:
${docsContent}`;
  });

  // 4. Configure the chat model
  const model = new ChatOllama({
    model: "qwen3:4b",
    temperature: 0,
  });

  const agent = createAgent({
    model,
    tools: [],
    middleware: [ragMiddleware],
  });

  // 5. Ask a question
  // const question =
  //   // "As of May 31, 2023, how many million shares had Nike purchased?";
  //   // "What was Nike revenue in 2023 & 2025 and from which town Nike has grown into world famous footwear?";
  //   // "What are VICC and Non VICC Contracts?";
  //   "What are different types of VICC and Non VICC Contracts? and How they are different?";

  // console.time("Agent response");

  // const result = await agent.invoke({
  //   messages: [{ role: "user", content: question }],
  // });

  // console.timeEnd("Agent response");

  // const lastMessage = result.messages.at(-1);

  // console.log("\nQuestion:", question);
  // console.log("\nAnswer:", lastMessage?.content);
  return agent;
}

createGraph().catch((error) => {
  console.error("RAG chat failed:", error);
  process.exitCode = 1;
});

export const graph = createGraph();
