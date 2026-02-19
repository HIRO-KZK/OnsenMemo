package com.example.retroonsenmemo.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.onsenmemo.service.MailService;
import com.example.retroonsenmemo.model.OnsenMemo;
import com.example.retroonsenmemo.repository.OnsenRepository;
import com.example.retroonsenmemo.service.OnsenService;
import com.example.retroonsenmemo.service.PDFmaker;
import com.example.retroonsenmemo.util.ImageConverter1;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class OnsenController {

    private final OnsenRepository repository;
    private final OnsenService service;
    private final MailService mailService;
    private final PDFmaker pdfService;
    

    public OnsenController(OnsenRepository repository, OnsenService service, MailService mailService,PDFmaker pdfService) {
        this.repository = repository;
        this.service = service;
        this.mailService = mailService;
        this.pdfService = pdfService;

    }

    @GetMapping("/")
    public String intro() {
        return "intro";
    }

    @GetMapping("/home")
    public String index(@RequestParam(name = "sort", required = false) String sort, Model model) {
        List<OnsenMemo> onsens;

        if ("desc".equals(sort)) {
            onsens = repository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "rating"));
        } else if ("asc".equals(sort)) {
            onsens = repository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "rating"));
        } else {
            onsens = repository.findAll();
        }

        model.addAttribute("onsens", onsens);
        return "index";
    }
    

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("onsenMemo", new OnsenMemo());
        return "form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute OnsenMemo onsenMemo,
                       @RequestParam("imageFile") MultipartFile imageFile,
                       Model model, RedirectAttributes redirectAttributes) throws IOException, InterruptedException {

        Optional<OnsenMemo> existing = repository.findByName(onsenMemo.getName());
        if (existing.isPresent() && (onsenMemo.getId() == null || !existing.get().getId().equals(onsenMemo.getId()))) {
            model.addAttribute("onsenMemo", onsenMemo);
            model.addAttribute("errorMessage", "この温泉はすでに登録されています。");
            return "form";
        }

        if (!imageFile.isEmpty()) {
            String originalFilename = imageFile.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
            String baseName = UUID.randomUUID().toString();
            Path uploadDir = Paths.get("src/main/resources/static/images/uploads");
            Files.createDirectories(uploadDir);

            if (extension.equals("heic")) {
                Path tempPath = Paths.get("temp/" + baseName + ".heic");
                Files.createDirectories(tempPath.getParent());
                Files.copy(imageFile.getInputStream(), tempPath, StandardCopyOption.REPLACE_EXISTING);

                String jpegPath = ImageConverter1.convertHeicToJpeg(tempPath.toFile());
                if (jpegPath != null && Files.exists(Paths.get(jpegPath))) {
                    Path finalPath = uploadDir.resolve(baseName + ".jpg");
                    Files.move(Paths.get(jpegPath), finalPath, StandardCopyOption.REPLACE_EXISTING);
                    onsenMemo.setImagePath("/images/uploads/" + finalPath.getFileName().toString());
                }
            } else if (extension.matches("jpg|jpeg|png")) {
                Path finalPath = uploadDir.resolve(baseName + "_" + originalFilename);
                Files.copy(imageFile.getInputStream(), finalPath, StandardCopyOption.REPLACE_EXISTING);
                onsenMemo.setImagePath("/images/uploads/" + finalPath.getFileName().toString());
            }
        }

        if (onsenMemo.getImagePath() == null || onsenMemo.getImagePath().isEmpty()) {
            onsenMemo.setImagePath("/images/default.jpg");
        }

        repository.save(onsenMemo);
        redirectAttributes.addFlashAttribute("successMessage", "湯の記憶が刻まれました");
        return "redirect:/home";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        OnsenMemo memo = repository.findById(id).orElseThrow();
        model.addAttribute("onsenMemo", memo);
        return "form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/home";
    }

    @GetMapping("/search")
    public String search(@RequestParam("keyword") String keyword, Model model) {
        List<OnsenMemo> results = repository.findByKeyword(keyword);
        model.addAttribute("keyword", keyword);
        model.addAttribute("noResults", results.isEmpty());
        model.addAttribute("onsens", results);
        return "index";
    }

    @GetMapping("/nearby")
    public String nearby(@RequestParam double lat,
                         @RequestParam double lon,
                         Model model) {
        List<OnsenMemo> nearbyOnsens = service.findNearby(lat, lon);
        model.addAttribute("onsens", nearbyOnsens);
        model.addAttribute("keyword", "現在地周辺");
        model.addAttribute("noResults", nearbyOnsens.isEmpty());
        return "index";
    }

    @PostMapping("/send-mail-single")
    public String sendSingle(@RequestParam Long onsenId,
                             @RequestParam String email,
                             RedirectAttributes redirectAttributes) {

        Optional<OnsenMemo> optional = repository.findById(onsenId);
        if (optional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "指定された温泉が見つかりませんでした。");
            return "redirect:/home";
        }

        try {
            // MailService側で例外を握りつぶさず、ここに伝える
            mailService.sendSingleOnsen(email, optional.get());
            redirectAttributes.addFlashAttribute("successMessage", "湯けむりの便りを1件届けました 📮");
        } catch (org.springframework.mail.MailAuthenticationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "認証に失敗しました（アプリパスワード／Google設定を確認）。");
        } catch (org.springframework.mail.MailException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "湯けむりの便りを届けられませんでした 😿");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "想定外のエラーが発生しました。もう一度お試しください。");
        }

        return "redirect:/home";
    }
    
    @GetMapping("/export/pdf")
    public void exportPdf(@RequestParam List<Long> ids, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=onsen-list.pdf");

        pdfService.generateSelectedOnsenList(response.getOutputStream(), ids);
    }
    
}