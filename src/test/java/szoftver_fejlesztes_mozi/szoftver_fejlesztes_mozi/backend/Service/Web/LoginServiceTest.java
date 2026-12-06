package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Felhasznalok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FelhasznalokRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Util.JelszoUtil;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private FelhasznalokRepository felhasznalokRepository;

    @InjectMocks
    private LoginService loginService;

    @Test
    void testAuthenticateUserNotFound() {
        String username = "ismeretlen";
        String rawPassword = "jelszo123";
        when(felhasznalokRepository.findById(username)).thenReturn(Optional.empty());
        Felhasznalok result = loginService.authenticate(username, rawPassword);
        assertNull(result);
        verify(felhasznalokRepository, times(1)).findById(username);
    }

    @Test
    void testAuthenticateSuccess() {
        String username = "manager";
        String rawPassword = "jelszo";
        String encryptedPassword = "titkositott_jelszo";
        Felhasznalok mockUser = Felhasznalok.builder()
                .regisztraltnev(username)
                .jelszo(encryptedPassword)
                .build();

        when(felhasznalokRepository.findById(username)).thenReturn(Optional.of(mockUser));

        try (MockedStatic<JelszoUtil> mockedJelszoUtil = mockStatic(JelszoUtil.class)) {
            mockedJelszoUtil.when(() -> JelszoUtil.shiftPassword(rawPassword)).thenReturn(encryptedPassword);
            Felhasznalok result = loginService.authenticate(username, rawPassword);
            assertNotNull(result);
            assertEquals(username, result.getRegisztraltnev());
            assertEquals(encryptedPassword, result.getJelszo());
        }
        verify(felhasznalokRepository, times(1)).findById(username);
    }

    @Test
    void testAuthenticateWrongPassword() {
        String username = "manager";
        String rawPassword = "rosszJelszo";
        String encryptedWrongPassword = "titkositott_rosszjelszo";
        String correctEncryptedPassword = "titkositott_jelszo";
        Felhasznalok mockUser = Felhasznalok.builder()
                .regisztraltnev(username)
                .jelszo(correctEncryptedPassword)
                .build();
        when(felhasznalokRepository.findById(username)).thenReturn(Optional.of(mockUser));
        try (MockedStatic<JelszoUtil> mockedJelszoUtil = mockStatic(JelszoUtil.class)) {
            mockedJelszoUtil.when(() -> JelszoUtil.shiftPassword(rawPassword)).thenReturn(encryptedWrongPassword);
            Felhasznalok result = loginService.authenticate(username, rawPassword);
            assertNull(result);
        }
        verify(felhasznalokRepository, times(1)).findById(username);
    }

    @Test
    void testAuthenticateThreadInterrupted() {
        String username = "manager";
        String rawPassword = "jelszo";
        when(felhasznalokRepository.findById(username)).thenReturn(Optional.empty());
        Thread.currentThread().interrupt();
        try {
            Felhasznalok result = loginService.authenticate(username, rawPassword);
            assertNull(result);
        } finally {
            Thread.interrupted();
        }
        verify(felhasznalokRepository, times(1)).findById(username);
    }
}
