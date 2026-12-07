package id.ac.stis.mahasiswa.controller;

import id.ac.stis.mahasiswa.entity.Mahasiswa;
import id.ac.stis.mahasiswa.service.MahasiswaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MahasiswaController {
    private final MahasiswaService service;
    public MahasiswaController(MahasiswaService service) { this.service = service; }

    @GetMapping("/")
    public String home() { return "redirect:/dashboard"; }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalMahasiswa", service.countAll());
        model.addAttribute("jumlahPerJurusan", service.dashboardJurusan());
        return "dashboard";
    }

    @GetMapping("/mahasiswa")
    public String list(@RequestParam(required=false) String keyword,
                      @RequestParam(defaultValue="0") int page,
                      @RequestParam(defaultValue="10") int size,
                      @RequestParam(defaultValue="nim") String sort,
                      @RequestParam(defaultValue="asc") String direction,
                      Model model) {
        Page<Mahasiswa> mahasiswaPage = service.findPage(keyword, page, size, sort, direction);
        model.addAttribute("mahasiswaPage", mahasiswaPage);
        model.addAttribute("mahasiswaList", mahasiswaPage.getContent());
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("size", size);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        return "mahasiswa/list";
    }

    @GetMapping("/mahasiswa/baru")
    public String createForm(Model model) {
        model.addAttribute("mahasiswa", new Mahasiswa());
        model.addAttribute("formTitle", "Tambah Mahasiswa");
        model.addAttribute("editMode", false);
        return "mahasiswa/form";
    }

    @PostMapping("/mahasiswa")
    public String save(@Valid @ModelAttribute("mahasiswa") Mahasiswa mahasiswa,
                       BindingResult result,
                       @RequestParam(defaultValue="false") boolean editMode,
                       @RequestParam(required=false) String originalNim,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", editMode ? "Edit Mahasiswa" : "Tambah Mahasiswa");
            model.addAttribute("editMode", editMode);
            model.addAttribute("originalNim", originalNim);
            return "mahasiswa/form";
        }
        try {
            if (editMode) {
                if (originalNim == null || originalNim.isBlank()) {
                    throw new IllegalArgumentException("NIM asli tidak ditemukan.");
                }
                service.update(originalNim, mahasiswa);
            } else {
                service.save(mahasiswa, false);
            }
            redirect.addFlashAttribute("success", editMode ? "Data mahasiswa berhasil diperbarui." : "Data mahasiswa berhasil ditambahkan.");
            return "redirect:/mahasiswa";
        } catch (IllegalArgumentException e) {
            model.addAttribute("formTitle", editMode ? "Edit Mahasiswa" : "Tambah Mahasiswa");
            model.addAttribute("editMode", editMode);
            model.addAttribute("originalNim", originalNim);
            model.addAttribute("error", e.getMessage());
            return "mahasiswa/form";
        }
    }

    @GetMapping("/mahasiswa/{nim}")
    public String detail(@PathVariable String nim, Model model) {
        model.addAttribute("mahasiswa", service.findByNim(nim));
        return "mahasiswa/detail";
    }

    @GetMapping("/mahasiswa/{nim}/edit")
    public String editForm(@PathVariable String nim, Model model) {
        model.addAttribute("mahasiswa", service.findByNim(nim));
        model.addAttribute("formTitle", "Edit Mahasiswa");
        model.addAttribute("editMode", true);
        model.addAttribute("originalNim", nim);
        return "mahasiswa/form";
    }

    @PostMapping("/mahasiswa/{nim}/hapus")
    public String delete(@PathVariable String nim, RedirectAttributes redirect) {
        service.deleteByNim(nim);
        redirect.addFlashAttribute("success", "Data mahasiswa berhasil dihapus.");
        return "redirect:/mahasiswa";
    }
}
