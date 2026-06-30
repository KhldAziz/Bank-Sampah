import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GudangTest {

    private Gudang gudang;

    @BeforeEach
    void setUp() {

        gudang = new Gudang(
                "G01",
                "Gudang Utama",
                100
        );
    }

    @Test
    void testTambahSampahBerhasil()
            throws WarehouseFullException {

        gudang.tambahSampah(20);

        assertEquals(
                20,
                gudang.getBeratSekarang()
        );
    }

    @Test
    void testGudangPenuh()
            throws WarehouseFullException {

        gudang.tambahSampah(90);

        assertThrows(
                WarehouseFullException.class,
                () -> gudang.tambahSampah(20)
        );
    }

    @Test
    void testBeratMinus() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gudang.tambahSampah(-10)
        );
    }

    @Test
    void testBeratNol() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gudang.tambahSampah(0)
        );
    }
}