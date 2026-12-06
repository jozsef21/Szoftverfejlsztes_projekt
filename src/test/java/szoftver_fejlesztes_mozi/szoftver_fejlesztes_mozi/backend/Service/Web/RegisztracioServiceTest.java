package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Felhasznalok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FelhasznalokRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Util.JelszoUtil;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisztracioServiceTest {

    @Mock
    private FelhasznalokRepository userRepository;

    @InjectMocks
    private RegisztracioService regisztracioService;

    @Test
    void testRegisterUserAlreadyExists() {
        String username = "letezoUser";
        String name = "Minta Elek";
        String password = "jelszo123";

        when(userRepository.existsByregisztraltnev(username)).thenReturn(true);

        boolean result = regisztracioService.registerUser(username, name, password);

        assertFalse(result);
        verify(userRepository, times(1)).existsByregisztraltnev(username);
        verify(userRepository, never()).save(any(Felhasznalok.class));
    }

    @Test
    void testRegisterUserSuccess() {
        String username = "ujUser";
        String name = "Teszt Elek";
        String password = "titkosJelszo22";
        String encryptedPassword = "titkositott_jelszo22";

        when(userRepository.existsByregisztraltnev(username)).thenReturn(false);

        try (MockedStatic<JelszoUtil> mockedJelszoUtil = mockStatic(JelszoUtil.class)) {
            mockedJelszoUtil.when(() -> JelszoUtil.shiftPassword(password)).thenReturn(encryptedPassword);

            boolean result = regisztracioService.registerUser(username, name, password);

            assertTrue(result);
        }

        verify(userRepository, times(1)).existsByregisztraltnev(username);

        ArgumentCaptor<Felhasznalok> captor = ArgumentCaptor.forClass(Felhasznalok.class);
        verify(userRepository, times(1)).save(captor.capture());

        Felhasznalok savedUser = captor.getValue();
        assertEquals(username, savedUser.getRegisztraltnev());
        assertEquals(name, savedUser.getNev());
        assertEquals(encryptedPassword, savedUser.getJelszo());
    }

    @Test
    void testRegisterUserThreadInterrupted() {
        String username = "ujUser";
        String name = "Teszt Elek";
        String password = "titkosJelszo";
        when(userRepository.existsByregisztraltnev(username)).thenReturn(false);
        Thread.currentThread().interrupt();
        try {
            boolean result = regisztracioService.registerUser(username, name, password);
            assertTrue(result);
        } finally {
            Thread.interrupted();
        }
        verify(userRepository, times(1)).existsByregisztraltnev(username);
        verify(userRepository, times(1)).save(any(Felhasznalok.class));
    }
}