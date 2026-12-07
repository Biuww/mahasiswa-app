package id.ac.stis.mahasiswa.controller;

import id.ac.stis.mahasiswa.service.MahasiswaNotFoundException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MahasiswaNotFoundException.class)
    public String notFound(MahasiswaNotFoundException ex, Model model) {
        model.addAttribute("title", "Data tidak ditemukan");
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String general(Exception ex, Model model) {
        model.addAttribute("title", "Terjadi kesalahan");
        model.addAttribute("message", "Operasi tidak dapat diproses. Periksa kembali data atau coba beberapa saat lagi.");
        return "error";
    }
}
