package dev.syncidea.lab.files;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class FilenameExtensionTest {
    @Test
    void preservesOriginalCaseAndCharacters() {
        assertEquals(Optional.of("PDF"), FilenameExtension.extensionOf("annual report.PDF"));
        assertEquals(Optional.of("текст"), FilenameExtension.extensionOf("отчёт.текст"));
    }

    @Test
    void usesOnlyTheLastDot() {
        assertEquals(Optional.of("gz"), FilenameExtension.extensionOf("archive.tar.gz"));
    }

    @Test
    void ignoresASingleLeadingDot() {
        assertEquals(Optional.empty(), FilenameExtension.extensionOf(".gitignore"));
        assertEquals(Optional.of("json"), FilenameExtension.extensionOf(".config.json"));
    }

    @Test
    void returnsEmptyWithoutAnExtension() {
        assertEquals(Optional.empty(), FilenameExtension.extensionOf("README"));
        assertEquals(Optional.empty(), FilenameExtension.extensionOf("draft.txt."));
        assertEquals(Optional.empty(), FilenameExtension.extensionOf("."));
    }

    @Test
    void rejectsPathsAndBlankNames() {
        assertThrows(IllegalArgumentException.class, () -> FilenameExtension.extensionOf("dir/report.pdf"));
        assertThrows(IllegalArgumentException.class, () -> FilenameExtension.extensionOf("dir\\report.pdf"));
        assertThrows(IllegalArgumentException.class, () -> FilenameExtension.extensionOf(""));
        assertThrows(IllegalArgumentException.class, () -> FilenameExtension.extensionOf(" \t "));
    }

    @Test
    void rejectsMissingName() {
        assertThrows(NullPointerException.class, () -> FilenameExtension.extensionOf(null));
    }
}
