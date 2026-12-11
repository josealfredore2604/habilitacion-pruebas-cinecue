package co.edu.cue.cinecue.modelo;

public enum TipoSala {

    DOS_D("2D"),
    TRES_D("3D"),
    VIP("VIP");

    private final String etiqueta;

    TipoSala(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
