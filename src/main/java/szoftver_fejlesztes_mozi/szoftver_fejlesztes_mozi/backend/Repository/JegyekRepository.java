package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Jegyek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;

import java.util.List;

@Repository
public interface JegyekRepository extends JpaRepository<Jegyek, Integer> {
    List<Jegyek> findByVetites(Vetitesek vetites);
}
