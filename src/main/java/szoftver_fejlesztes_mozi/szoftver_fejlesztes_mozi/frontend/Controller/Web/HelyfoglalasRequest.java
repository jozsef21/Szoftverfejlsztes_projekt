package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Web;

import lombok.Data;
import java.util.List;

@Data
public class HelyfoglalasRequest {
    private Integer vetitesId;
    private List<HelyDto> helyek;
    private int diakDb;
    private int nyugdijasDb;
    private int gyerekDb;

    @Data
    public static class HelyDto {
        private int sor;
        private int oszlop;
    }
}
