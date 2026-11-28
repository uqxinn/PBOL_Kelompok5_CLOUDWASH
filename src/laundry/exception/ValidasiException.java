package laundry.exception;

public class ValidasiException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidasiException(String pesan) {
        super(pesan);
    }

    public ValidasiException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}