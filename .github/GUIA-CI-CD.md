# Guia CI/CD - AuraReviews

## 1. Subir el proyecto a GitHub

### 1.1 Crear repositorio en GitHub
1. Ve a [github.com/new](https://github.com/new)
2. Nombre del repositorio: `AuraReviews`
3. Deja la visibilidad en **Public** (o Private si prefieres)
4. **NO** marques "Add a README" ni ".gitignore" (ya lo tenemos en local)
5. Haz clic en **Create repository**

### 1.2 Subir el codigo desde la terminal
Abre una terminal en la carpeta del proyecto y ejecuta:

```bash
git init
git add .
git commit -m "Proyecto AuraReviews con CI/CD"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/AuraReviews.git
git push -u origin main
```

> Sustituye `TU_USUARIO` por tu nombre de usuario de GitHub.

---

## 2. Verificar que los workflows funcionan

Una vez hecho el push, ve a tu repositorio en GitHub y haz clic en la pestana **Actions**. Veras que los workflows de CI que se activan con `on: push` ya se han ejecutado automaticamente.

---

## 3. Configurar secretos (para CD #6 y CD #8)

Los workflows CD #6 (SSH) y CD #8 (Guardian de Secretos) necesitan secretos configurados en GitHub.

### 3.1 Acceder a la configuracion de secretos
1. Ve a tu repositorio en GitHub
2. Haz clic en **Settings** (pestana de arriba a la derecha)
3. En el menu lateral izquierdo, busca **Secrets and variables** > **Actions**
4. Haz clic en **New repository secret**

### 3.2 Secretos necesarios para CD #8 (Guardian de Secretos)
Crea el siguiente secreto:

| Nombre | Valor | Descripcion |
|--------|-------|-------------|
| `DB_PASSWORD` | (tu contrasena de MySQL) | Contrasena de la base de datos de produccion |

### 3.3 Secretos necesarios para CD #6 (Despliegue SSH)
Crea los siguientes secretos:

| Nombre | Valor | Descripcion |
|--------|-------|-------------|
| `SSH_HOST` | `192.168.1.100` (ejemplo) | IP o dominio del servidor remoto |
| `SSH_USERNAME` | `deploy` (ejemplo) | Usuario SSH del servidor |
| `SSH_KEY` | (contenido de tu clave privada) | Clave privada SSH completa (incluyendo BEGIN y END) |

> Para obtener tu clave SSH privada, ejecuta `cat ~/.ssh/id_rsa` en tu terminal. Si no tienes una, genera una con `ssh-keygen -t rsa -b 4096`.

---

## 4. Ejecutar workflows manuales (workflow_dispatch)

Los workflows CD #1, CD #2, CD #5, CD #6 y CD #8 usan `workflow_dispatch`, lo que significa que se ejecutan manualmente.

1. Ve a la pestana **Actions** de tu repositorio
2. En el menu lateral izquierdo, selecciona el workflow que quieras ejecutar (ej: "CD #1 - Boton de Despliegue Manual")
3. Haz clic en el boton **Run workflow**
4. Selecciona la rama (normalmente `main`)
5. Haz clic en **Run workflow** (boton verde)

---

## 5. Probar el workflow de la rama feature-dev (CI #2)

Para probar el CI #2 (Filtro de Desarrollo) que solo se activa en la rama `feature-dev`:

```bash
git checkout -b feature-dev
git push -u origin feature-dev
```

Al hacer push a esa rama, el workflow CI #2 se activara automaticamente.

---

## 6. Crear un tag para probar Releases (CD #3)

Para probar el CD #3 (Publicacion de Releases) que se activa con tags que empiezan por `v`:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Esto creara automaticamente una Release en GitHub con el JAR adjunto.

---

## 7. Activar GitHub Pages para Javadoc (CD #4)

Para que el workflow CD #4 despliegue el Javadoc en GitHub Pages:

1. Ve a **Settings** > **Pages** en tu repositorio
2. En **Source**, selecciona **Deploy from a branch**
3. En **Branch**, selecciona `gh-pages` y la carpeta `/ (root)`
4. Haz clic en **Save**

> La primera vez, el workflow CD #4 creara la rama `gh-pages` automaticamente al hacer push a `main`.

---

## 8. Descargar artefactos (Surefire Reports, JARs)

Cuando un workflow sube artefactos (CI #6, CD #2, CD #8):

1. Ve a la pestana **Actions**
2. Haz clic en la ejecucion del workflow que te interese
3. En la parte inferior de la pagina, veras la seccion **Artifacts**
4. Haz clic en el nombre del artefacto para descargarlo como ZIP

---

## Resumen de workflows creados

### CI (Integracion Continua)

| # | Nombre | Se activa con | Que hace |
|---|--------|---------------|----------|
| 1 | Vigilante Universal | Push a cualquier rama | Compila el proyecto |
| 2 | Filtro de Desarrollo | Push a `feature-dev` | Compila y ejecuta tests |
| 3 | Estandar Java 21 | Push a cualquier rama | Verifica Java 21 Zulu y compila |
| 4 | Limpieza y Silencio | Push a cualquier rama | `mvn -B clean test` (modo batch) |
| 5 | Memoria Inteligente | Push a cualquier rama | Tests con cache de Maven |
| 6 | Evidencias Desastre | Push a cualquier rama | Tests + sube Surefire si falla |
| 7 | Camaleon Multiplataforma | Push a cualquier rama | Tests en Ubuntu, Windows y macOS |
| 8 | Escaneo Vulnerabilidades | Push a cualquier rama | OWASP Dependency-Check |

### CD (Despliegue Continuo)

| # | Nombre | Se activa con | Que hace |
|---|--------|---------------|----------|
| 1 | Boton Despliegue Manual | Boton manual | Genera el paquete JAR |
| 2 | Almacen de Ejecutables | Boton manual | Genera JAR y lo sube como artefacto |
| 3 | Publicacion Releases | Tag `v*` | Crea Release con JAR adjunto |
| 4 | Documentacion Javadoc | Push a main/master | Javadoc en GitHub Pages |
| 5 | Notificador de Estado | Boton manual | Genera JAR + mensaje con fecha y autor |
| 6 | Despliegue SSH | Boton manual | Envia JAR al servidor via SCP |
| 7 | Flujos Encadenados | CI #1 completado | Solo despliega si CI pasa |
| 8 | Guardian de Secretos | Boton manual | JAR con contrasena BD inyectada |
