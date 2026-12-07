package id.ac.stis.mahasiswa.repository;

import id.ac.stis.mahasiswa.entity.Mahasiswa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MahasiswaRepository extends JpaRepository<Mahasiswa, String> {
    Page<Mahasiswa> findByNimContainingIgnoreCaseOrNamaContainingIgnoreCase(
            String nim, String nama, Pageable pageable);

    List<Mahasiswa> findByNimContainingIgnoreCaseOrNamaContainingIgnoreCase(
            String nim, String nama);

    @Query("select m.jurusan, count(m) from Mahasiswa m group by m.jurusan order by m.jurusan")
    List<Object[]> countMahasiswaPerJurusan();

    @Query("select count(m) from Mahasiswa m where m.jurusan = :jurusan")
    long countByJurusan(@Param("jurusan") String jurusan);
}
