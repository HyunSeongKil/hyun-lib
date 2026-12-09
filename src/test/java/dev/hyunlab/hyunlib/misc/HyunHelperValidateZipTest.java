package dev.hyunlab.hyunlib.misc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HyunHelperValidateZipTest {
  @TempDir
  Path tempDir;

  @Test
  void validateZip_doesNotCreateExtractionDirectory() throws IOException {
    Path source = tempDir.resolve("source.txt");
    Path zipPath = tempDir.resolve("archive.zip");
    Files.writeString(source, "content");
    HyunHelper.compressPathToZip(List.of(source), zipPath, null);
    Set<Path> extractionPathsBefore = findValidationTempDirectories();

    assertTrue(HyunHelper.validateZip(zipPath, null));
    assertTrue(findValidationTempDirectories().equals(extractionPathsBefore));
  }

  @Test
  void validateZip_rejectsWrongPassword() throws IOException {
    Path source = tempDir.resolve("source.txt");
    Path zipPath = tempDir.resolve("encrypted.zip");
    Files.writeString(source, "secret");
    HyunHelper.compressPathToZip(List.of(source), zipPath, "correct-password");

    assertTrue(HyunHelper.validateZip(zipPath, "correct-password"));
    assertThrows(IOException.class, () -> HyunHelper.validateZip(zipPath, "wrong-password"));
  }

  @Test
  void validateZip_rejectsInvalidOrMissingFile() throws IOException {
    Path invalidZip = tempDir.resolve("invalid.zip");
    Files.writeString(invalidZip, "not a zip");

    assertFalse(HyunHelper.validateZip(invalidZip, null));
    assertFalse(HyunHelper.validateZip(tempDir.resolve("missing.zip"), null));
    assertFalse(HyunHelper.validateZip(null, null));
  }

  private Set<Path> findValidationTempDirectories() throws IOException {
    Path tempDirectory = Path.of(System.getProperty("java.io.tmpdir"));
    try (var paths = Files.list(tempDirectory)) {
      return paths
          .filter(path -> path.getFileName().toString().startsWith("hyunlib-validate-zip-"))
          .collect(Collectors.toSet());
    }
  }
}
