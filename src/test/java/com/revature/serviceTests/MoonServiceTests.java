package com.revature.serviceTests;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.exceptions.MoonFail;
import com.revature.planetarium.repository.moon.MoonDaoImp;
import com.revature.planetarium.service.moon.MoonServiceImp;
import com.revature.utility.Image;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class MoonServiceTests {
    // Replace the DAO with a mock so these tests do not access SQLite.
    @Mock
    private MoonDaoImp moonDao;

    // Run the real service with the mock DAO injected into it.
    @InjectMocks
    private MoonServiceImp moonService;

    // Moon creation: valid names and optional images.
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/serviceTestData/happyMoonCreation.csv", numLinesToSkip = 1)
    public void happyMoonCreation(String name, int planetId, String filename) throws IOException, SQLException {
        // Each CSV row supplies a name, planet ID and optional image.
        Moon moon = new Moon(0, name, planetId);
        if (filename != null) {
            moon.setImageData(Image.convertImageToBase64String(filename));
        }
        // Simulate an available name and a successful save.
        Mockito.when(moonDao.readMoon(name)).thenReturn(Optional.empty());
        Mockito.when(moonDao.createMoon(moon)).thenReturn(Optional.of(moon));

        Assertions.assertTrue(moonService.createMoon(moon), "Moon creation should succeed");
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/serviceTestData/sadMoonCreation.csv", numLinesToSkip = 1)
    public void sadMoonCreation(String name, String expectedMessage) {
        // CSV empty fields arrive as null; use an empty name for validation.
        Moon moon = new Moon(0, name == null ? "" : name, 1);
        // Capture the service exception and check its message.
        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.createMoon(moon));
        Assertions.assertEquals(expectedMessage, error.getMessage());
    }

    @Test
    public void duplicateMoonCreation() throws SQLException {
        Moon moon = new Moon(0, "Luna", 1);
        // Pretend Luna already exists, even on a different planet.
        Mockito.when(moonDao.readMoon("Luna")).thenReturn(Optional.of(new Moon(1, "Luna", 2)));
        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.createMoon(moon));
        Assertions.assertEquals("Invalid moon name", error.getMessage());
    }

    @Test
    public void invalidMoonImage() {
        // Use enough bytes to check both image signatures safely.
        Moon moon = new Moon(0, "NewMoon", 1, new byte[8]);
        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.createMoon(moon));
        Assertions.assertEquals("Invalid file type", error.getMessage());
    }

    @Test
    public void failedMoonCreation() throws SQLException {
        Moon moon = new Moon(0, "NewMoon", 1);
        Mockito.when(moonDao.readMoon("NewMoon")).thenReturn(Optional.empty());
        // Validation passes, but the DAO reports no created moon.
        Mockito.when(moonDao.createMoon(moon)).thenReturn(Optional.empty());
        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.createMoon(moon));
        Assertions.assertEquals("Failed to create moon", error.getMessage());
    }

    @Test
    public void moonCreationInvalidPlanetFromDao() throws SQLException {
        // The service maps a database failure to a generic creation error.
        Moon moon = new Moon(0, "NewMoon", -1);
        Mockito.when(moonDao.readMoon("NewMoon")).thenReturn(Optional.empty());
        Mockito.when(moonDao.createMoon(moon)).thenThrow(new SQLException("Invalid planet identifier"));
        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.createMoon(moon));
        Assertions.assertEquals("Could not create new moon", error.getMessage());
    }

    // Moon retrieval for a planet.
    @Test
    public void happyMoonRetrievalForPlanet() throws SQLException {
        // Supply a list from the mock and check that the service returns it.
        List<Moon> moons = new ArrayList<>();
        moons.add(new Moon(1, "Luna", 1));
        Mockito.when(moonDao.readMoonsByPlanet(1)).thenReturn(moons);

        List<Moon> response = moonService.selectByPlanet(1);
        Assertions.assertEquals(moons, response, "Expected the planet's moons");
    }

    @Test
    public void moonRetrievalWithNoMoons() throws SQLException {
        Mockito.when(moonDao.readMoonsByPlanet(103)).thenReturn(List.of());
        Assertions.assertTrue(moonService.selectByPlanet(103).isEmpty(), "Expected no moons");
    }

    @Test
    public void moonRetrievalDatabaseFailure() throws SQLException {
        // Simulate a SQL error to check how the service reports it.
        Mockito.when(moonDao.readMoonsByPlanet(1)).thenThrow(new SQLException("Database error"));
        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.selectByPlanet(1));
        Assertions.assertEquals("Database error", error.getMessage());
    }

    // Moon deletion.
    @Test
    public void happyMoonDeletion() throws SQLException {
        Mockito.when(moonDao.deleteMoon("Luna")).thenReturn(true);
        Assertions.assertTrue(moonService.deleteMoon("Luna"), "Deletion should succeed");
    }

    @Test
    public void sadMoonDeletion() throws SQLException {
        // A false result means the DAO did not delete a moon.
        Mockito.when(moonDao.deleteMoon("Unknown")).thenReturn(false);
        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.deleteMoon("Unknown"));
        Assertions.assertEquals("Could not delete the moon", error.getMessage());
    }

    @Test
    public void moonDeletionDatabaseFailure() throws SQLException {
        // A SQL exception follows a different error path from a false result.
        Mockito.when(moonDao.deleteMoon("Luna")).thenThrow(new SQLException("Database error"));
        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.deleteMoon("Luna"));
        Assertions.assertEquals("Moon delete failed, please try again", error.getMessage());
    }
    // Spec: a user can't delete a moon they don't own.
// EXPECTED TO FAIL: deleteMoon never checks who owns the moon.
    @Test
    public void moonDeletionNotOwned() throws SQLException {
        // Titan belongs to Superman. The DAO would delete it if asked.
        Mockito.when(moonDao.deleteMoon("Titan")).thenReturn(true);

        MoonFail error = Assertions.assertThrows(MoonFail.class, () -> moonService.deleteMoon("Titan"));
        Assertions.assertEquals("Invalid planet identifier", error.getMessage());

    }
}
