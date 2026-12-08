// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Clase base de la Jerarquia de Herencia (Nivel 1): Persona.
 * Subclases: Empleado y Cliente.
 */
public abstract class Persona {
    private String nombre;
    private String apellidos;
    private String telefono;
    private String correo;

    public Persona(String nombre, String apellidos, String telefono, String correo) {
        setNombre(nombre);
        setApellidos(apellidos);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public abstract String getClavePrimaria();

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new IllegalArgumentException("Los apellidos son obligatorios.");
        }
        this.apellidos = apellidos.trim();
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El telefono es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty() || !correo.contains("@")) {
            throw new IllegalArgumentException("El correo electronico no es valido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Persona otra = (Persona) obj;
        String k1 = getClavePrimaria();
        String k2 = otra.getClavePrimaria();
        return k1 != null && k1.equalsIgnoreCase(k2);
    }

    @Override
    public int hashCode() {
        String k = getClavePrimaria();
        return k == null ? 0 : k.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " | Tel: " + telefono + " | Correo: " + correo;
    }
}
