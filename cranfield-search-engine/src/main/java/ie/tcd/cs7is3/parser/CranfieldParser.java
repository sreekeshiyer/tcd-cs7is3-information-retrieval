package ie.tcd.cs7is3.parser;

import ie.tcd.cs7is3.model.CranfieldDocument;
import ie.tcd.cs7is3.model.CranfieldQuery;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Read and parse Cranfield Collection files cran.all
public class CranfieldParser {

    public static List<CranfieldDocument> parseDocuments(String filePath) throws IOException {
        List<CranfieldDocument> documents = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            CranfieldDocument currentDoc = null;
            String currentTag = null;
            StringBuilder textBuffer = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith(".I")) {
                    // Save previous document if exists
                    if (currentDoc != null) {
                        flushDocField(currentDoc, currentTag, textBuffer.toString().trim());
                        documents.add(currentDoc);
                    }
                    // Start new document
                    currentDoc = new CranfieldDocument();
                    String idPart = trimmed.substring(2).trim();
                    currentDoc.setId(idPart.replaceFirst("^0+(?!$)", ""));
                    currentTag = null;
                    textBuffer.setLength(0);
                } else if (trimmed.startsWith(".T") || trimmed.startsWith(".A") || 
                           trimmed.startsWith(".B") || trimmed.startsWith(".W")) {
                    // Flush accumulated text into previous tag
                    if (currentDoc != null && currentTag != null) {
                        flushDocField(currentDoc, currentTag, textBuffer.toString().trim());
                    }
                    currentTag = trimmed.substring(1, 2);
                    textBuffer.setLength(0);
                    // Check if content begins on the same line as the tag
                    if (trimmed.length() > 2) {
                        String remainder = trimmed.substring(2).trim();
                        if (!remainder.isEmpty()) {
                            textBuffer.append(remainder).append(" ");
                        }
                    }
                } else {
                    // Append line content to buffer
                    textBuffer.append(line).append(" ");
                }
            }

            // Flush the last document
            if (currentDoc != null) {
                if (currentTag != null) {
                    flushDocField(currentDoc, currentTag, textBuffer.toString().trim());
                }
                documents.add(currentDoc);
            }
        }

        return documents;
    }

    private static void flushDocField(CranfieldDocument doc, String tag, String content) {
        if (tag == null || content == null) return;
        switch (tag) {
            case "T":
                doc.setTitle(content);
                break;
            case "A":
                doc.setAuthor(content);
                break;
            case "B":
                doc.setBibliography(content);
                break;
            case "W":
                doc.setWords(content);
                break;
        }
    }

    //Parses the Cranfield queries (cran.qry).
     
    public static List<CranfieldQuery> parseQueries(String filePath) throws IOException {
        List<CranfieldQuery> queries = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            StringBuilder queryBuffer = new StringBuilder();
            boolean readingQuery = false;

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith(".I")) {
                    if (queryBuffer.length() > 0) {
                        // NOTE: In the classic Cranfield dataset, cran.qry labels queries with gaps
                        // (e.g. 001, 002, 004, 008... up to 365), but cranqrel numbers the 225 queries
                        // sequentially from 1 to 225. We assign the sequential 1-based ID:
                        String seqId = String.valueOf(queries.size() + 1);
                        queries.add(new CranfieldQuery(seqId, queryBuffer.toString().trim()));
                    }
                    queryBuffer.setLength(0);
                    readingQuery = false;
                } else if (trimmed.startsWith(".W")) {
                    readingQuery = true;
                    // Check if query text starts on the same line as .W
                    if (trimmed.length() > 2) {
                        String remainder = trimmed.substring(2).trim();
                        if (!remainder.isEmpty()) {
                            queryBuffer.append(remainder).append(" ");
                        }
                    }
                } else if (readingQuery) {
                    queryBuffer.append(line).append(" ");
                }
            }

            // Flush final query
            if (queryBuffer.length() > 0) {
                String seqId = String.valueOf(queries.size() + 1);
                queries.add(new CranfieldQuery(seqId, queryBuffer.toString().trim()));
            }
        }

        return queries;
    }
}
