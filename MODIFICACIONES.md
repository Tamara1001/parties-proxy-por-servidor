# Qué cambia

Para usar en un proxy donde sólo algunos servidores comparten grupo. Los servidores que tienen su propio `/party` lo conservan, y al seguir a quien lidera no se saca a nadie de ellos.

| Archivo | Original | Modificado |
|---|---|---|
| `adp-core/velocity/.../VelocityCommandImpl.java` | `/party` del proxy existe en todos los servidores | Sólo donde se tiene `parties.user.help` |
| `velocity/.../VelocityFollowListener.java` | Al cambiar de servidor quien lidera, mueve a todo el grupo | Mueve sólo a quien tiene `parties.user.follow` en el servidor donde está |
| `velocity/.../VelocityFollowListener.java` | — | Reenvía `/party` y `/p` al servidor donde no se tiene `parties.user.help` |

Los dos permisos se dan por servidor. Con LuckPerms en Velocity, el contexto `world` es el servidor donde está la persona:

`lp group default permission set parties.user.help true server=<proxy> world=<servidor>`

Para poder compilar todo desde acá, además:
- `adp-core/` trae el código de la biblioteca ADP-Core. Su versión pasa a `1.8.10-modificado`, y Parties usa esa.
- Lombok de ADP-Core sube de 1.18.24 a 1.18.44, la misma que usa Parties.

El primer commit es el código original sin tocar. Con `git show HEAD` se ven los cambios.

## De dónde sale

| Parte | Origen | Licencia |
|---|---|---|
| Parties 3.2.18 | https://github.com/AlessioDP/Parties, commit `97b03f25f054c2d47f4adae41b9b07f64357165d` | AGPL-3.0 (`LICENSE`) |
| ADP-Core 1.8.10 | https://github.com/AlessioDP/ADP-Core, commit `c0e312caa88ca2367ff3099194c37a2b013da915` | MIT (`adp-core/LICENSE`) |

Las modificaciones se entregan bajo AGPL-3.0. No se incluyen `.github` ni `.travis.yml`, que son la automatización de los repositorios originales.

## Compilar

Con Java 25 y conexión a internet, desde esta carpeta (en Windows, `mvnw.cmd`):

```sh
cd adp-core
./mvnw -Dmaven.compiler.version=3.13.0 -Dmaven.compiler.proc=full -DskipTests install
cd ..
./mvnw -Dmaven.compiler.version=3.13.0 -Dmaven.compiler.proc=full package
```

El jar queda en `output/target/`. Los dos parámetros del compilador hacen falta desde Java 23. En ADP-Core se saltean las pruebas porque su versión de Mockito no funciona con Java 25.
