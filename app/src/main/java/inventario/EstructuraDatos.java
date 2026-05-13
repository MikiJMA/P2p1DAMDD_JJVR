package inventario;

public class EstructuraDatos {
    private String nomUsuario;
    private String edaUsuario;
    private String corUsuario;

    public EstructuraDatos() {}

    public EstructuraDatos(String nomUsuario, String edaUsuario, String corUsuario) {
        this.nomUsuario = nomUsuario;
        this.edaUsuario = edaUsuario;
        this.corUsuario = corUsuario;
    }

    public String getNomUsuario() { return nomUsuario; }
    public void setNomUsuario(String nomUsuario) { this.nomUsuario = nomUsuario; }
    public String getEdaUsuario() { return edaUsuario; }
    public void setEdaUsuario(String edaUsuario) { this.edaUsuario = edaUsuario; }
    public String getCorUsuario() { return corUsuario; }
    public void setCorUsuario(String corUsuario) { this.corUsuario = corUsuario; }
}