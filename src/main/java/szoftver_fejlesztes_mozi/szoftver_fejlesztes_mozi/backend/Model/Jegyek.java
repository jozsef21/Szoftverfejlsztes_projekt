package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Jegyek {
    @Id
    @GeneratedValue
    private Integer id;
    @ManyToOne
    @JoinColumn(name = "vetites_id")
    private Vetitesek vetites;

    @ManyToOne
    @JoinColumn(name = "regisztralt_nev")
    private Felhasznalok regisztraltNev;

    @ManyToOne
    @JoinColumn(name = "elnevezes")
    private Kedvezmenyek kedvezmenyNev;

    private Integer sorszam;
    private Integer oszlopszam;
    private Integer veglegesAr;
}
