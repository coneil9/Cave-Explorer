package persistence;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class CaveReaderErrorTest {

    @Test
    void readNonExistentFileThrowsIOException() {
        CaveReader r = new CaveReader("./data/this_file_does_not_exist.json");
        assertThrows(java.io.IOException.class, r::read);
    }
}