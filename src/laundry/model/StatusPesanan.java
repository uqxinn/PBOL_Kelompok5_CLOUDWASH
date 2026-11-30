package laundry.model;

public enum StatusPesanan {
    DITERIMA,
    DIPROSES,
    SELESAI,
    DIAMBIL,
    BATAL;

    public StatusPesanan berikutnya() {
        switch (this) {
            case DITERIMA:
                return DIPROSES;
            case DIPROSES:
                return SELESAI;
            case SELESAI:
                return DIAMBIL;
            default:
                return null;
        }
    }
}
