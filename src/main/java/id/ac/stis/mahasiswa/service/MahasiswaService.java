package id.ac.stis.mahasiswa.service;

import id.ac.stis.mahasiswa.entity.Mahasiswa;
import id.ac.stis.mahasiswa.repository.MahasiswaRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class MahasiswaService {
    private final MahasiswaRepository repository;

    public MahasiswaService(MahasiswaRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Mahasiswa> findAll() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Page<Mahasiswa> findPage(String keyword, int page, int size, String sort, String direction) {
        String sortField = Set.of("nim", "nama", "jurusan", "tanggalLahir").contains(sort) ? sort : "nim";
        Sort order = "desc".equalsIgnoreCase(direction) ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 50)), order);
        if (keyword == null || keyword.isBlank()) return repository.findAll(pageable);
        String q = keyword.trim();
        return repository.findByNimContainingIgnoreCaseOrNamaContainingIgnoreCase(q, q, pageable);
    }

    @Transactional(readOnly = true)
    public Mahasiswa findByNim(String nim) {
        return repository.findById(nim).orElseThrow(() -> new MahasiswaNotFoundException("Mahasiswa dengan NIM " + nim + " tidak ditemukan."));
    }

    public Mahasiswa save(Mahasiswa mahasiswa, boolean editMode) {
        String nim = mahasiswa.getNim() == null ? "" : mahasiswa.getNim().trim();
        mahasiswa.setNim(nim);
        boolean exists = repository.existsById(nim);
        if (!editMode && exists) throw new IllegalArgumentException("NIM sudah digunakan. Silakan gunakan NIM lain.");
        if (editMode && !exists) throw new MahasiswaNotFoundException("Data mahasiswa yang akan diperbarui tidak ditemukan.");
        return repository.save(mahasiswa);
    }

    public void update(String originalNim, Mahasiswa formData) {
        Mahasiswa current = findByNim(originalNim);
        current.setNama(formData.getNama());
        current.setJurusan(formData.getJurusan());
        current.setTanggalLahir(formData.getTanggalLahir());
        repository.save(current);
    }

    public void deleteByNim(String nim) { repository.delete(findByNim(nim)); }

    @Transactional(readOnly = true)
    public List<Mahasiswa> search(String keyword) {
        String q = keyword == null ? "" : keyword.trim();
        return repository.findByNimContainingIgnoreCaseOrNamaContainingIgnoreCase(q, q);
    }

    @Transactional(readOnly = true)
    public long countAll() { return repository.count(); }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> dashboardJurusan() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : repository.countMahasiswaPerJurusan()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("jurusan", row[0]);
            item.put("jumlah", row[1]);
            result.add(item);
        }
        return result;
    }
}
