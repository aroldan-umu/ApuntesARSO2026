package segundum.modelo;

public enum EstadoProducto {
	NUEVO(1), COMO_NUEVO(2), BUEN_ESTADO(3), ACEPTABLE(4), PARA_PIEZAS(5), REPARAR(6);
	
	private final int nivel;

    EstadoProducto(int nivel) {
    	this.nivel = nivel; 
    
    }
    public int getNivel() {
    	return nivel;
    }
}