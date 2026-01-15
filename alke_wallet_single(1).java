import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * ALKE WALLET v1.0
 * Sistema de Billetera Digital
 * 
 * Empresa: Alkemy Digital
 * Autor: CGaticaL
 * Problemática: Brindar a los usuarios una solución segura y fácil de usar
 * para administrar sus activos financieros de manera digital.
 * 
 * @author CGaticaL
 * @version 1.0
 */
public class AlkeWallet {
    
    // ==================== CLASE PRINCIPAL ====================
    public static void main(String[] args) {
        MenuPrincipal menu = new MenuPrincipal();
        menu.iniciar();
    }
    
    // ==================== ENUMERACIÓN MONEDA ====================
    enum Moneda {
        CLP("Peso Chileno", "$", 1.0),
        USD("Dólar Estadounidense", "USD", 950.0),
        EUR("Euro", "€", 1050.0);
        
        private final String nombre;
        private final String simbolo;
        private final double tasaCambioDesdeClp;
        
        Moneda(String nombre, String simbolo, double tasaCambioDesdeClp) {
            this.nombre = nombre;
            this.simbolo = simbolo;
            this.tasaCambioDesdeClp = tasaCambioDesdeClp;
        }
        
        public String getNombre() { return nombre; }
        public String getSimbolo() { return simbolo; }
        public double getTasaCambioDesdeClp() { return tasaCambioDesdeClp; }
        
        public static double convertir(double monto, Moneda origen, Moneda destino) {
            double montoEnClp = monto * origen.getTasaCambioDesdeClp();
            return montoEnClp / destino.getTasaCambioDesdeClp();
        }
    }
    
    // ==================== ENUMERACIÓN TIPO TRANSACCIÓN ====================
    enum TipoTransaccion {
        DEPOSITO("Depósito"),
        RETIRO("Retiro"),
        CONVERSION("Conversión");
        
        private String nombre;
        
        TipoTransaccion(String nombre) {
            this.nombre = nombre;
        }
        
        public String getNombre() { return nombre; }
    }
    
    // ==================== CLASE USUARIO ====================
    static class Usuario {
        private String rut;
        private String nombre;
        private String apellido;
        private String email;
        private String password;
        private LocalDateTime fechaCreacion;
        private boolean activo;
        
        public Usuario(String rut, String nombre, String apellido, String email, String password) {
            this.rut = rut;
            this.nombre = nombre;
            this.apellido = apellido;
            this.email = email;
            this.password = password;
            this.fechaCreacion = LocalDateTime.now();
            this.activo = true;
        }
        
        public String getRut() { return rut; }
        public String getNombre() { return nombre; }
        public String getApellido() { return apellido; }
        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public boolean isActivo() { return activo; }
        public String getNombreCompleto() { return nombre + " " + apellido; }
        
        @Override
        public String toString() {
            return "Usuario: " + getNombreCompleto() + " (RUT: " + rut + ", Email: " + email + ")";
        }
    }
    
    // ==================== CLASE TRANSACCIÓN ====================
    static class Transaccion {
        private static int contadorId = 1;
        
        private int id;
        private String numeroCuenta;
        private TipoTransaccion tipo;
        private double monto;
        private Moneda moneda;
        private LocalDateTime fecha;
        private String descripcion;
        
        public Transaccion(String numeroCuenta, TipoTransaccion tipo, double monto, 
                          Moneda moneda, String descripcion) {
            this.id = contadorId++;
            this.numeroCuenta = numeroCuenta;
            this.tipo = tipo;
            this.monto = monto;
            this.moneda = moneda;
            this.fecha = LocalDateTime.now();
            this.descripcion = descripcion;
        }
        
        public String getNumeroCuenta() { return numeroCuenta; }
        public TipoTransaccion getTipo() { return tipo; }
        public double getMonto() { return monto; }
        public Moneda getMoneda() { return moneda; }
        
        @Override
        public String toString() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            return String.format("[%s] %s - %s: %s%.2f - %s",
                fecha.format(formatter),
                tipo.getNombre(),
                numeroCuenta,
                moneda.getSimbolo(),
                monto,
                descripcion);
        }
    }
    
    // ==================== CLASE CUENTA ====================
    static class Cuenta {
        private String numeroCuenta;
        private String rutTitular;
        private Moneda moneda;
        private double saldo;
        private LocalDateTime fechaCreacion;
        private boolean activa;
        private List<Transaccion> transacciones;
        
        public Cuenta(String rutTitular, Moneda moneda) {
            this.numeroCuenta = generarNumeroCuenta();
            this.rutTitular = rutTitular;
            this.moneda = moneda;
            this.saldo = 0.0;
            this.fechaCreacion = LocalDateTime.now();
            this.activa = true;
            this.transacciones = new ArrayList<>();
        }
        
        private String generarNumeroCuenta() {
            return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        
        public boolean depositar(double monto) {
            if (monto <= 0) return false;
            this.saldo += monto;
            return true;
        }
        
        public boolean retirar(double monto) {
            if (monto <= 0 || monto > this.saldo) return false;
            this.saldo -= monto;
            return true;
        }
        
        public void agregarTransaccion(Transaccion transaccion) {
            this.transacciones.add(transaccion);
        }
        
        public String getNumeroCuenta() { return numeroCuenta; }
        public String getRutTitular() { return rutTitular; }
        public Moneda getMoneda() { return moneda; }
        public void setMoneda(Moneda moneda) { this.moneda = moneda; }
        public double getSaldo() { return saldo; }
        public void setSaldo(double saldo) { this.saldo = saldo; }
        public boolean isActiva() { return activa; }
        public List<Transaccion> getTransacciones() { return new ArrayList<>(transacciones); }
        
        @Override
        public String toString() {
            return "Cuenta N°" + numeroCuenta + " - " + moneda.getNombre() + 
                   " - Saldo: " + moneda.getSimbolo() + String.format("%.2f", saldo);
        }
    }
    
    // ==================== VALIDADOR RUT ====================
    static class ValidadorRUT {
        
        public static boolean validar(String rut) {
            if (rut == null || rut.isEmpty()) return false;
            
            rut = rut.replace(".", "").replace("-", "").toUpperCase();
            if (rut.length() < 2) return false;
            
            String numero = rut.substring(0, rut.length() - 1);
            char digitoVerificador = rut.charAt(rut.length() - 1);
            
            try {
                Integer.parseInt(numero);
            } catch (NumberFormatException e) {
                return false;
            }
            
            char dvCalculado = calcularDigitoVerificador(numero);
            return digitoVerificador == dvCalculado;
        }
        
        private static char calcularDigitoVerificador(String numero) {
            int suma = 0;
            int multiplicador = 2;
            
            for (int i = numero.length() - 1; i >= 0; i--) {
                suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
                multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
            }
            
            int resto = 11 - (suma % 11);
            
            if (resto == 11) return '0';
            else if (resto == 10) return 'K';
            else return Character.forDigit(resto, 10);
        }
        
        public static String formatear(String rut) {
            if (rut == null || rut.isEmpty()) return "";
            
            rut = rut.replace(".", "").replace("-", "").toUpperCase();
            if (rut.length() < 2) return rut;
            
            String numero = rut.substring(0, rut.length() - 1);
            char dv = rut.charAt(rut.length() - 1);
            
            StringBuilder rutFormateado = new StringBuilder();
            int contador = 0;
            
            for (int i = numero.length() - 1; i >= 0; i--) {
                if (contador == 3) {
                    rutFormateado.insert(0, ".");
                    contador = 0;
                }
                rutFormateado.insert(0, numero.charAt(i));
                contador++;
            }
            
            rutFormateado.append("-").append(dv);
            return rutFormateado.toString();
        }
    }
    
    // ==================== VALIDADOR EMAIL ====================
    static class ValidadorEmail {
        private static final String EMAIL_PATTERN = 
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);
        
        public static boolean validar(String email) {
            if (email == null || email.isEmpty()) return false;
            return pattern.matcher(email).matches();
        }
        
        public static String normalizar(String email) {
            if (email == null) return "";
            return email.trim().toLowerCase();
        }
    }
    
    // ==================== SERVICIO USUARIO ====================
    static class UsuarioService {
        private Map<String, Usuario> usuarios;
        private Usuario usuarioActual;
        
        public UsuarioService() {
            this.usuarios = new HashMap<>();
            this.usuarioActual = null;
        }
        
        public boolean registrarUsuario(String rut, String nombre, String apellido, 
                                       String email, String password) {
            if (!ValidadorRUT.validar(rut)) {
                System.out.println("❌ Error: RUT inválido");
                return false;
            }
            
            String rutFormateado = ValidadorRUT.formatear(rut);
            
            if (usuarios.containsKey(rutFormateado)) {
                System.out.println("❌ Error: Usuario ya registrado");
                return false;
            }
            
            String emailNormalizado = ValidadorEmail.normalizar(email);
            if (!ValidadorEmail.validar(emailNormalizado)) {
                System.out.println("❌ Error: Email inválido");
                return false;
            }
            
            if (password == null || password.length() < 6) {
                System.out.println("❌ Error: La contraseña debe tener al menos 6 caracteres");
                return false;
            }
            
            Usuario nuevoUsuario = new Usuario(rutFormateado, nombre, apellido, 
                                              emailNormalizado, password);
            usuarios.put(rutFormateado, nuevoUsuario);
            
            System.out.println("✅ Usuario registrado exitosamente: " + nuevoUsuario.getNombreCompleto());
            return true;
        }
        
        public boolean iniciarSesion(String rut, String password) {
            String rutFormateado = ValidadorRUT.formatear(rut);
            
            if (!usuarios.containsKey(rutFormateado)) {
                System.out.println("❌ Error: Usuario no encontrado");
                return false;
            }
            
            Usuario usuario = usuarios.get(rutFormateado);
            
            if (!usuario.getPassword().equals(password)) {
                System.out.println("❌ Error: Contraseña incorrecta");
                return false;
            }
            
            if (!usuario.isActivo()) {
                System.out.println("❌ Error: Usuario inactivo");
                return false;
            }
            
            this.usuarioActual = usuario;
            System.out.println("✅ Bienvenido/a, " + usuario.getNombreCompleto());
            return true;
        }
        
        public void cerrarSesion() {
            if (usuarioActual != null) {
                System.out.println("👋 Hasta pronto, " + usuarioActual.getNombreCompleto());
                usuarioActual = null;
            }
        }
        
        public Usuario getUsuarioActual() { return usuarioActual; }
        public boolean hayUsuarioAutenticado() { return usuarioActual != null; }
    }
    
    // ==================== SERVICIO TRANSACCIÓN ====================
    static class TransaccionService {
        private List<Transaccion> transacciones;
        
        public TransaccionService() {
            this.transacciones = new ArrayList<>();
        }
        
        public void registrarTransaccion(Transaccion transaccion) {
            transacciones.add(transaccion);
        }
        
        public List<Transaccion> obtenerTransaccionesPorCuenta(String numeroCuenta) {
            return transacciones.stream()
                .filter(t -> t.getNumeroCuenta().equals(numeroCuenta))
                .collect(Collectors.toList());
        }
        
        public void mostrarHistorial(String numeroCuenta) {
            List<Transaccion> historial = obtenerTransaccionesPorCuenta(numeroCuenta);
            
            if (historial.isEmpty()) {
                System.out.println("📋 No hay transacciones registradas para esta cuenta");
                return;
            }
            
            System.out.println("\n📋 HISTORIAL DE TRANSACCIONES");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Cuenta: " + numeroCuenta);
            System.out.println("Total de transacciones: " + historial.size());
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            
            for (Transaccion t : historial) {
                System.out.println(t);
            }
            
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        }
    }
    
    // ==================== SERVICIO CUENTA ====================
    static class CuentaService {
        private Map<String, Cuenta> cuentas;
        private TransaccionService transaccionService;
        
        public CuentaService(TransaccionService transaccionService) {
            this.cuentas = new HashMap<>();
            this.transaccionService = transaccionService;
        }
        
        public Cuenta crearCuenta(String rutTitular, Moneda moneda) {
            Cuenta nuevaCuenta = new Cuenta(rutTitular, moneda);
            cuentas.put(nuevaCuenta.getNumeroCuenta(), nuevaCuenta);
            
            System.out.println("✅ Cuenta creada exitosamente:");
            System.out.println("   Número: " + nuevaCuenta.getNumeroCuenta());
            System.out.println("   Moneda: " + moneda.getNombre());
            
            return nuevaCuenta;
        }
        
        public boolean depositar(String numeroCuenta, double monto) {
            Cuenta cuenta = cuentas.get(numeroCuenta);
            
            if (cuenta == null) {
                System.out.println("❌ Error: Cuenta no encontrada");
                return false;
            }
            
            if (!cuenta.isActiva()) {
                System.out.println("❌ Error: La cuenta está inactiva");
                return false;
            }
            
            if (cuenta.depositar(monto)) {
                Transaccion transaccion = new Transaccion(numeroCuenta, TipoTransaccion.DEPOSITO,
                    monto, cuenta.getMoneda(), "Depósito en cuenta");
                cuenta.agregarTransaccion(transaccion);
                transaccionService.registrarTransaccion(transaccion);
                
                System.out.println("✅ Depósito exitoso de " + cuenta.getMoneda().getSimbolo() + 
                                 String.format("%.2f", monto));
                System.out.println("   Saldo actual: " + cuenta.getMoneda().getSimbolo() + 
                                 String.format("%.2f", cuenta.getSaldo()));
                return true;
            }
            
            System.out.println("❌ Error: No se pudo realizar el depósito");
            return false;
        }
        
        public boolean retirar(String numeroCuenta, double monto) {
            Cuenta cuenta = cuentas.get(numeroCuenta);
            
            if (cuenta == null) {
                System.out.println("❌ Error: Cuenta no encontrada");
                return false;
            }
            
            if (!cuenta.isActiva()) {
                System.out.println("❌ Error: La cuenta está inactiva");
                return false;
            }
            
            if (cuenta.retirar(monto)) {
                Transaccion transaccion = new Transaccion(numeroCuenta, TipoTransaccion.RETIRO,
                    monto, cuenta.getMoneda(), "Retiro de cuenta");
                cuenta.agregarTransaccion(transaccion);
                transaccionService.registrarTransaccion(transaccion);
                
                System.out.println("✅ Retiro exitoso de " + cuenta.getMoneda().getSimbolo() + 
                                 String.format("%.2f", monto));
                System.out.println("   Saldo actual: " + cuenta.getMoneda().getSimbolo() + 
                                 String.format("%.2f", cuenta.getSaldo()));
                return true;
            }
            
            System.out.println("❌ Error: Saldo insuficiente");
            return false;
        }
        
        public void consultarSaldo(String numeroCuenta) {
            Cuenta cuenta = cuentas.get(numeroCuenta);
            
            if (cuenta == null) {
                System.out.println("❌ Error: Cuenta no encontrada");
                return;
            }
            
            System.out.println("\n💰 SALDO DE CUENTA");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Cuenta: " + cuenta.getNumeroCuenta());
            System.out.println("Moneda: " + cuenta.getMoneda().getNombre());
            System.out.println("Saldo:  " + cuenta.getMoneda().getSimbolo() + 
                             String.format("%.2f", cuenta.getSaldo()));
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        }
        
        public Cuenta obtenerCuenta(String numeroCuenta) {
            return cuentas.get(numeroCuenta);
        }
        
        public List<Cuenta> obtenerCuentasPorUsuario(String rut) {
            return cuentas.values().stream()
                .filter(c -> c.getRutTitular().equals(rut))
                .collect(Collectors.toList());
        }
    }
    
    // ==================== SERVICIO CONVERSIÓN ====================
    static class ConversionService {
        private CuentaService cuentaService;
        
        public ConversionService(CuentaService cuentaService) {
            this.cuentaService = cuentaService;
        }
        
        public void mostrarTasasDeCambio() {
            System.out.println("\n💱 TASAS DE CAMBIO ACTUALES");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Moneda Base: Peso Chileno (CLP)");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            
            for (Moneda moneda : Moneda.values()) {
                if (moneda != Moneda.CLP) {
                    double tasaCompra = moneda.getTasaCambioDesdeClp();
                    double tasaVenta = 1.0 / tasaCompra;
                    
                    System.out.printf("1 %s = $%.2f CLP\n", moneda.name(), tasaCompra);
                    System.out.printf("$1 CLP = %.6f %s\n", tasaVenta, moneda.name());
                    System.out.println("----------------------------------------");
                }
            }
            System.out.println();
        }
        
        public boolean convertirMoneda(String numeroCuenta, Moneda monedaDestino) {
            Cuenta cuenta = cuentaService.obtenerCuenta(numeroCuenta);
            
            if (cuenta == null) {
                System.out.println("❌ Error: Cuenta no encontrada");
                return false;
            }
            
            if (!cuenta.isActiva()) {
                System.out.println("❌ Error: La cuenta está inactiva");
                return false;
            }
            
            Moneda monedaOrigen = cuenta.getMoneda();
            
            if (monedaOrigen == monedaDestino) {
                System.out.println("❌ Error: La cuenta ya está en " + monedaDestino.getNombre());
                return false;
            }
            
            double saldoOriginal = cuenta.getSaldo();
            double saldoConvertido = Moneda.convertir(saldoOriginal, monedaOrigen, monedaDestino);
            
            cuenta.setMoneda(monedaDestino);
            cuenta.setSaldo(saldoConvertido);
            
            String descripcion = String.format("Conversión de %s%.2f %s a %s%.2f %s",
                monedaOrigen.getSimbolo(), saldoOriginal, monedaOrigen.name(),
                monedaDestino.getSimbolo(), saldoConvertido, monedaDestino.name());
            
            Transaccion transaccion = new Transaccion(numeroCuenta, TipoTransaccion.CONVERSION,
                saldoConvertido, monedaDestino, descripcion);
            cuenta.agregarTransaccion(transaccion);
            
            System.out.println("\n✅ CONVERSIÓN EXITOSA");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Moneda origen: " + monedaOrigen.getNombre());
            System.out.println("Saldo original: " + monedaOrigen.getSimbolo() + 
                             String.format("%.2f", saldoOriginal));
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Moneda destino: " + monedaDestino.getNombre());
            System.out.println("Saldo convertido: " + monedaDestino.getSimbolo() + 
                             String.format("%.2f", saldoConvertido));
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            
            return true;
        }
    }
    
    // ==================== MENÚ PRINCIPAL ====================
    static class MenuPrincipal {
        private Scanner scanner;
        private UsuarioService usuarioService;
        private CuentaService cuentaService;
        private TransaccionService transaccionService;
        private ConversionService conversionService;
        
        public MenuPrincipal() {
            this.scanner = new Scanner(System.in);
            this.transaccionService = new TransaccionService();
            this.cuentaService = new CuentaService(transaccionService);
            this.conversionService = new ConversionService(cuentaService);
            this.usuarioService = new UsuarioService();
        }
        
        public void iniciar() {
            mostrarBienvenida();
            
            while (true) {
                if (!usuarioService.hayUsuarioAutenticado()) {
                    if (!menuAutenticacion()) break;
                } else {
                    if (!menuPrincipal()) break;
                }
            }
            
            mostrarDespedida();
        }
        
        private void mostrarBienvenida() {
            System.out.println("\n╔════════════════════════════════════════╗");
            System.out.println("║                                        ║");
            System.out.println("║      💰 ALKE WALLET v1.0 💰           ║");
            System.out.println("║                                        ║");
            System.out.println("║   Tu billetera digital segura 🔐       ║");
            System.out.println("║                                        ║");
            System.out.println("║   Desarrollado por: CGaticaL           ║");
            System.out.println("║   Empresa: Alkemy Digital              ║");
            System.out.println("║                                        ║");
            System.out.println("╚════════════════════════════════════════╝\n");
        }
        
        private boolean menuAutenticacion() {
            System.out.println("\n┌─────────────────────────────┐");
            System.out.println("│   MENÚ DE AUTENTICACIÓN     │");
            System.out.println("├─────────────────────────────┤");
            System.out.println("│ 1. Iniciar sesión           │");
            System.out.println("│ 2. Registrarse              │");
            System.out.println("│ 3. Salir                    │");
            System.out.println("└─────────────────────────────┘");
            System.out.print("\nSeleccione una opción: ");
            
            int opcion = leerEntero();
            
            switch (opcion) {
                case 1: iniciarSesion(); break;
                case 2: registrarUsuario(); break;
                case 3: return false;
                default: System.out.println("❌ Opción no válida");
            }
            
            return true;
        }
        
        private boolean menuPrincipal() {
            Usuario usuario = usuarioService.getUsuarioActual();
            
            System.out.println("\n┌─────────────────────────────────────────┐");
            System.out.println("│        MENÚ PRINCIPAL                   │");
            System.out.println("│  Usuario: " + usuario.getNombreCompleto());
            System.out.println("├─────────────────────────────────────────┤");
            System.out.println("│ 1. Crear nueva cuenta                   │");
            System.out.println("│ 2. Depositar dinero                     │");
            System.out.println("│ 3. Retirar dinero                       │");
            System.out.println("│ 4. Consultar saldo                      │");
            System.out.println("│ 5. Convertir moneda                     │");
            System.out.println("│ 6. Ver historial de transacciones       │");
            System.out.println("│ 7. Ver tasas de cambio                  │");
            System.out.println("│ 8. Listar todas mis cuentas             │");
            System.out.println("│ 9. Cerrar sesión                        │");
            System.out.println("└─────────────────────────────────────────┘");
            System.out.print("\nSeleccione una opción: ");
            
            int opcion = leerEntero();
            
            switch (opcion) {
                case 1: crearCuenta(); break;
                case 2: depositarDinero(); break;
                case 3: retirarDinero(); break;
                case 4: consultarSaldo(); break;
                case 5: convertirMoneda(); break;
                case 6: verHistorial(); break;
                case 7: conversionService.mostrarTasasDeCambio(); break;
                case 8: listarCuentas(); break;
                case 9: usuarioService.cerrarSesion(); break;
                default: System.out.println("❌ Opción no válida");
            }
            
            return true;
        }
        
        private void iniciarSesion() {
            System.out.println("\n=== INICIAR SESIÓN ===");
            System.out.print("RUT: ");
            String rut = scanner.nextLine();
            System.out.print("Contraseña: ");
            String password = scanner.nextLine();
            
            usuarioService.iniciarSesion(rut, password);
        }
        
        private void registrarUsuario() {
            System.out.println("\n