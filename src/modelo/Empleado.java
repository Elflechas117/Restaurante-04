// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Subclase de Persona (Herencia Nivel 1).
 * Clave de ordenamiento lexicografico: RFC.
 */
public class Empleado extends Persona implements Comparable<Empleado> {
    private final String rfc;
    private String puesto;
    private String turno;
    private double salario;

    public Empleado(String rfc, String nombre, String apellidos, String telefono, String correo,
                    String puesto, String turno, double salario) {
        super(nombre, apellidos, telefono, correo);
        if (rfc == null || rfc.trim().isEmpty()) {
            throw new IllegalArgumentException("El RFC es obligatorio.");
        }
        this.rfc = rfc.trim().toUpperCase();
        setPuesto(puesto);
        setTurno(turno);
        setSalario(salario);
    }

    @Override
    public String getClavePrimaria() {
        return rfc;
    }

    public String getRfc() {
        return rfc;
    }

    public String getPuesto() {
        return puesto;
    }

    public void setPuesto(String puesto) {
        if (puesto == null || puesto.trim().isEmpty()) {
            throw new IllegalArgumentException("El puesto es obligatorio.");
        }
        this.puesto = puesto.trim();
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        if (turno == null || turno.trim().isEmpty()) {
            throw new IllegalArgumentException("El turno es obligatorio.");
        }
        this.turno = turno.trim();
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        if (Double.isNaN(salario) || Double.isInfinite(salario) || salario < 0.0) {
            throw new IllegalArgumentException("El salario debe ser un valor numerico no negativo.");
        }
        this.salario = salario;
    }

    @Override
    public int compareTo(Empleado otro) {
        return this.rfc.compareToIgnoreCase(otro.rfc);
    }

    @Override
    public String toString() {
        return "RFC: " + rfc + " | " + super.toString()
                + " | Puesto: " + puesto + " | Turno: " + turno
                + " | Salario: $" + String.format("%.2f", salario);
    }
}
