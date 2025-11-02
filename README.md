# MonitorRed_LoginTabs_IntelliJ_v8

Sistema ligero de **monitoreo de red** para SINFP (Soporte Industrial del Norte Fuerza y Proceso), desarrollado en **Java 21** con **Swing** y **SQLite**. Permite registrar equipos, monitorearlos en intervalos regulares y mantener un **historial de eventos** (éxitos y fallos) con fecha y hora.

## 📦 Stack
- **Java 21**
- **IntelliJ IDEA** (Community o Ultimate)
- **GUI**: Java Swing
- **DB**: SQLite (JDBC)
- **Control de versiones**: Git + GitHub

## ✨ Funcionalidades
- Login de usuario.
- Pestañas: **Activos**, **Inactivos** y **Todos**.
- **Borrado lógico** y **reactivación** de equipos.
- **Historial** de eventos: conectado / desconectado con fecha y hora.
- Configuración de intervalos de monitoreo.
- Exportación de logs (CSV/TXT) (*opcional*).

## 🗄️ Esquema de base de datos (SQLite)
```sql
CREATE TABLE Usuario (
  id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
  nombre TEXT NOT NULL,
  correo TEXT UNIQUE NOT NULL,
  contraseña TEXT NOT NULL
);

CREATE TABLE Equipo (
  id_equipo INTEGER PRIMARY KEY AUTOINCREMENT,
  nombre_equipo TEXT NOT NULL,
  ip TEXT UNIQUE NOT NULL,
  tipo TEXT,
  estado_actual TEXT,
  activo INTEGER DEFAULT 1,
  id_usuario INTEGER,
  FOREIGN KEY(id_usuario) REFERENCES Usuario(id_usuario)
);

CREATE TABLE Evento (
  id_evento INTEGER PRIMARY KEY AUTOINCREMENT,
  fecha_hora TEXT NOT NULL,
  tipo_evento TEXT NOT NULL,
  id_equipo INTEGER,
  FOREIGN KEY(id_equipo) REFERENCES Equipo(id_equipo)
);
```

> **Nota**: No subas archivos `.db` con datos reales. Usa datos de ejemplo o exclúyelos con `.gitignore`.

## ▶️ Cómo ejecutar (IntelliJ)
1. Clona el repositorio:
   ```bash
   git clone https://github.com/<tu_usuario>/<tu_repo>.git
   cd <tu_repo>
   ```
2. Abre la carpeta en **IntelliJ IDEA** → espera a que indexe el proyecto.
3. Verifica dependencias (si usas Maven/Gradle) o añade el **driver JDBC SQLite** al classpath.
4. Ejecuta la clase `Main` (o la que contenga `public static void main`).

## 🧪 Datos de prueba
- Crea un `seed.sql` con usuarios/equipos de ejemplo.
- Ejecuta el SQL desde tu inicializador de BD o al inicio de la app si la BD no existe.

## 🧭 Estructura sugerida
```
/src
  /main/java/com/sinfp/monitorred
    DBManager.java
    Equipo.java
    Evento.java
    Usuario.java
    MonitorRed.java
    GUIPrincipal.java
    Main.java
/resources
  schema.sql
  seed.sql
/docs
  SINFP_A.docx
  SINFP_B.docx
```

## 🛡️ Licencia
Este proyecto se distribuye bajo la licencia **MIT**. Consulta el archivo `LICENSE`.

## 🤝 Contribuir
1. Crea un branch: `git checkout -b feature/nueva-funcionalidad`
2. Guarda cambios: `git add . && git commit -m "feat: agrega X"`
3. Sube el branch: `git push origin feature/nueva-funcionalidad`
4. Abre un **Pull Request**

## 📋 Roadmap (corto)
- [ ] Parámetros de intervalo configurables desde GUI
- [ ] Exportación de historial a CSV
- [ ] Alertas por correo (SMTP)
- [ ] Pruebas unitarias (JUnit)
- [ ] Pipeline de CI (GitHub Actions)
