package be.donovan.spring_ai_rag.demo.web;

import be.donovan.spring_ai_rag.document.DocumentProcessingService;
import be.donovan.spring_ai_rag.model.DocumentMetadata;
import be.donovan.spring_ai_rag.pipeline.RagPipelineService;
import be.donovan.spring_ai_rag.demo.web.dto.DocumentInfo;
import be.donovan.spring_ai_rag.demo.web.dto.QueryRequest;
import be.donovan.spring_ai_rag.demo.web.dto.QueryResponse;
import be.donovan.spring_ai_rag.demo.web.dto.UploadResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DocumentController {
    
    private final RagPipelineService ragPipelineService;
    private final DocumentProcessingService documentProcessingService;
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    @GetMapping("/upload")
    public String uploadForm(Model model) {
        return "upload";
    }
    
    @PostMapping("/upload")
    public String uploadDocument(
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {
        
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a file to upload");
            return "redirect:/upload";
        }
        
        try {
            // Process and ingest the document
            int chunksCreated = processAndIngestDocument(file);
            
            UploadResponse response = UploadResponse.builder()
                    .success(true)
                    .message("Document uploaded and processed successfully")
                    .filename(file.getOriginalFilename())
                    .uploadedAt(LocalDateTime.now())
                    .chunksCreated(chunksCreated)
                    .build();
            
            redirectAttributes.addFlashAttribute("uploadResponse", response);
            return "redirect:/upload?success=true";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                    "Failed to process document: " + e.getMessage());
            return "redirect:/upload";
        }
    }
    
    @GetMapping("/query")
    public String queryForm(Model model) {
        if (!model.containsAttribute("queryRequest")) {
            model.addAttribute("queryRequest", new QueryRequest());
        }
        return "query";
    }
    
    @PostMapping("/query")
    public String processQuery(
            @Valid @ModelAttribute QueryRequest queryRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.queryRequest", bindingResult);
            redirectAttributes.addFlashAttribute("queryRequest", queryRequest);
            return "redirect:/query";
        }
        
        try {
            RagPipelineService.RAGResponse ragResponse = ragPipelineService.query(queryRequest.getQuery());
            QueryResponse queryResponse = QueryResponse.fromRagResponse(ragResponse);
            
            redirectAttributes.addFlashAttribute("queryResponse", queryResponse);
            return "redirect:/results";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                    "Failed to process query: " + e.getMessage());
            redirectAttributes.addFlashAttribute("queryRequest", queryRequest);
            return "redirect:/query";
        }
    }
    
    @GetMapping("/results")
    public String results(@ModelAttribute("queryResponse") QueryResponse queryResponse, Model model) {
        if (!model.containsAttribute("queryResponse")) {
            return "redirect:/query";
        }
        return "results";
    }
    
    @GetMapping("/documents")
    public String listDocuments(Model model) {
        try {
            List<DocumentMetadata> documents = ragPipelineService.listDocuments();
            List<DocumentInfo> documentInfos = documents.stream()
                    .map(doc -> DocumentInfo.builder()
                            .filename(doc.getSource())
                            .documentType(doc.getDocumentType())
                            .uploadedAt(doc.getTimestamp())
                            .source(doc.getSource())
                            .chunkCount(0) // We don't track chunk count per document currently
                            .build())
                    .toList();
            model.addAttribute("documents", documentInfos);
        } catch (Exception e) {
            model.addAttribute("error", "Failed to retrieve documents: " + e.getMessage());
            model.addAttribute("documents", List.<DocumentInfo>of());
        }
        return "documents";
    }
    
    private int processAndIngestDocument(MultipartFile file) throws IOException {
        // Read file content into byte array to allow multiple reads
        byte[] fileContent = file.getBytes();
        
        // Process document to get chunk estimate
        DocumentProcessingService.ProcessedDocument processed = 
                documentProcessingService.processDocument(
                        new ByteArrayInputStream(fileContent), 
                        file.getOriginalFilename());
        
        // Ingest into the pipeline
        ragPipelineService.ingestDocument(
                new ByteArrayInputStream(fileContent), 
                file.getOriginalFilename());
        
        // Estimate chunks (this is approximate - actual chunks are created during ingestion)
        // For a better count, we'd need to modify the pipeline to return chunk count
        // For now, return a placeholder based on paragraph count
        return processed.text().split("\n\n").length; // Rough estimate
    }
}

