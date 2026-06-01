package be.kdg.realestate.controller;

import be.kdg.realestate.service.AgentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

// Admin-only CSV upload that bulk-creates agents; the import itself runs asynchronously.
@Controller
@RequestMapping("/agents/upload")
@PreAuthorize("hasRole('ADMIN')")
public class AgentUploadController {

    private final AgentService agentService;

    public AgentUploadController(final AgentService agentService) {
        this.agentService = agentService;
    }

    @GetMapping
    public String showUploadForm() {
        return "agents/upload";
    }

    @PostMapping
    public String handleUpload(@RequestParam("file") final MultipartFile file,
                               final RedirectAttributes redirect) throws IOException {
        if (file.isEmpty()) {
            redirect.addFlashAttribute("errorMessage", "Please choose a non-empty CSV file.");
            return "redirect:/agents/upload";
        }

        // Open the stream on the request thread; the @Async import reads it on another thread,
        // so the request returns immediately.
        agentService.importAgents(file.getInputStream());

        redirect.addFlashAttribute("successMessage",
                "Upload received - agents are being imported in the background. "
                        + "Check the agents list in a few seconds.");
        return "redirect:/agents/upload";
    }
}
