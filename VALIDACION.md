# Sistema de Validación Completo - Sabor Gourmet Reservas

## 📋 Resumen de Validaciones Implementadas

Se ha implementado un sistema completo de validación usando **Thymeleaf**, **Jakarta Validation**, **Bootstrap 5** y **JavaScript** para proporcionar una experiencia de usuario robusta con validación en el lado del cliente y del servidor.

---

## 🎯 Componentes Implementados

### 1. **Validaciones en las Entidades (Backend)**

#### Cliente.java
- ✅ `nombreCompleto`: NotBlank, Size(3-100)
- ✅ `email`: NotBlank, Email, Unique
- ✅ `telefono`: NotBlank, Pattern (7-20 caracteres)

#### Mesa.java
- ✅ `numeroMesa`: NotNull, Positive, Unique
- ✅ `capacidad`: NotNull, Positive, Max(20)
- ✅ `disponible`: NotNull
- ✅ `ubicacion`: Validación personalizada
- ✅ `estado`: NotBlank

#### Reserva.java
- ✅ `fechaReserva`: NotNull, FutureOrPresent
- ✅ `horaReserva`: NotNull
- ✅ `cantidadPersonas`: NotNull, Positive, Max(20)
- ✅ `estado`: NotBlank
- ✅ `cliente`: NotNull (relación)
- ✅ `mesa`: NotNull (relación)
- ✅ `observaciones`: Size(max 500)

---

### 2. **Controladores con @Valid**

Todos los controladores implementan validación con:
```java
@PostMapping
public String guardar(@Valid @ModelAttribute Entity entity, 
                      BindingResult bindingResult,
                      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
        // Manejar errores
    }
    // Guardar entidad
}
```

**Controladores actualizados:**
- ✅ `ClienteController`
- ✅ `MesaController`
- ✅ `ReservaController`

---

### 3. **Formularios Thymeleaf con th:errors**

#### Características implementadas:

**🔴 Alerta de errores global:**
```html
<div th:if="${#fields.hasErrors('*')}" class="alert alert-danger">
    <ul>
        <li th:each="err : ${#fields.errors('*')}" th:text="${err}"></li>
    </ul>
</div>
```

**🔴 Validación por campo:**
```html
<input type="text" th:field="*{campo}" 
       class="form-control" 
       th:classappend="${#fields.hasErrors('campo')} ? 'is-invalid'">
<div class="invalid-feedback" th:if="${#fields.hasErrors('campo')}" 
     th:errors="*{campo}"></div>
```

**📝 Formularios actualizados:**
- ✅ `clientes/formulario-cliente.html`
- ✅ `mesas/listar.html` (formulario integrado)
- ✅ `reservas/crear.html`
- ✅ `reservas/editar.html`

---

### 4. **Validación JavaScript (Cliente)**

**Implementado en todos los formularios:**

```javascript
// Validación Bootstrap 5
(function () {
    'use strict';
    const forms = document.querySelectorAll('.needs-validation');
    Array.from(forms).forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });
})();
```

**Validaciones personalizadas:**
- ✅ Validación de fecha no pasada (reservas)
- ✅ Validación de formato de teléfono
- ✅ Feedback visual inmediato

---

### 5. **Mensajes de Validación Personalizados**

**Archivo:** `src/main/resources/messages.properties`

Contiene más de 50 mensajes personalizados en español:
- Mensajes genéricos de validación
- Mensajes específicos por entidad
- Mensajes de éxito/error
- Etiquetas de formularios
- Mensajes de confirmación

**Ejemplos:**
```properties
NotBlank.cliente.email=El email no puede estar vacío
Email.cliente.email=El email debe tener un formato válido
FutureOrPresent.reserva.fechaReserva=La fecha debe ser hoy o una fecha futura
Max.mesa.capacidad=La capacidad máxima es de {value} personas
```

---

### 6. **Configuración de Internacionalización**

**Archivo:** `config/MessageConfig.java`

```java
@Configuration
public class MessageConfig {
    @Bean
    public MessageSource messageSource() {
        // Configuración de mensajes en español
    }
    
    @Bean
    public LocaleResolver localeResolver() {
        // Español como idioma predeterminado
    }
    
    @Bean
    public LocalValidatorFactoryBean validator() {
        // Validator con mensajes personalizados
    }
}
```

**application.properties:**
```properties
spring.messages.basename=messages
spring.messages.encoding=UTF-8
spring.validation.enabled=true
```

---

## 🎨 Integración con Bootstrap 5

### Clases utilizadas:
- `form-control` - Inputs estilizados
- `form-select` - Selects estilizados
- `is-invalid` - Marca campo con error
- `invalid-feedback` - Mensaje de error
- `form-text` - Texto de ayuda
- `was-validated` - Clase para activar validación visual
- `needs-validation` - Clase para formularios con validación

### Alertas de error:
```html
<div class="alert alert-danger alert-dismissible fade show">
    <h6><i class="bi bi-exclamation-triangle"></i> Errores de Validación</h6>
    <ul>
        <li th:each="err : ${#fields.errors('*')}" th:text="${err}"></li>
    </ul>
    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
</div>
```

---

## 🔍 Tipos de Validación

### Backend (Jakarta Validation):
1. **@NotNull** - Campo no puede ser nulo
2. **@NotBlank** - Campo no puede estar vacío
3. **@Size** - Rango de caracteres
4. **@Email** - Formato de email válido
5. **@Pattern** - Expresión regular
6. **@Positive** - Número positivo
7. **@Max** - Valor máximo
8. **@FutureOrPresent** - Fecha actual o futura

### Frontend (HTML5 + JavaScript):
1. **required** - Campo obligatorio
2. **minlength/maxlength** - Longitud de texto
3. **min/max** - Valores numéricos
4. **pattern** - Validación por regex
5. **type="email"** - Email válido
6. **type="date"** - Fecha válida
7. **type="time"** - Hora válida
8. **Custom validation** - Validaciones personalizadas con JS

---

## 📱 Responsividad

Todas las validaciones son completamente responsivas gracias a Bootstrap 5:
- Formularios adaptables en móviles
- Mensajes de error legibles en pantallas pequeñas
- Iconos y alertas optimizadas
- Layout de columnas responsive (`col-md-6`, `col-lg-4`, etc.)

---

## ✅ Beneficios Implementados

1. ✨ **Experiencia de usuario mejorada**
   - Feedback inmediato de errores
   - Mensajes claros y en español
   - Validación antes de enviar al servidor

2. 🔒 **Seguridad**
   - Validación en cliente y servidor
   - Prevención de datos inválidos
   - Sanitización de inputs

3. 🎯 **Mantenibilidad**
   - Mensajes centralizados en properties
   - Validaciones reutilizables
   - Código limpio y organizado

4. 🌐 **Internacionalización**
   - Preparado para múltiples idiomas
   - Mensajes configurables
   - Locale español por defecto

---

## 🚀 Uso

### Para validar un formulario:
1. La entidad tiene anotaciones de validación
2. El controlador usa `@Valid`
3. El formulario HTML tiene `th:object` y `th:field`
4. Los errores se muestran con `th:errors`
5. JavaScript proporciona validación adicional

### Ejemplo completo:
```html
<form th:action="@{/entidad/guardar}" th:object="${entidad}" 
      method="post" class="needs-validation" novalidate>
    
    <div class="mb-3">
        <label class="form-label">Campo <span class="text-danger">*</span></label>
        <input th:field="*{campo}" class="form-control" 
               th:classappend="${#fields.hasErrors('campo')} ? 'is-invalid'" required>
        <div class="invalid-feedback" th:if="${#fields.hasErrors('campo')}" 
             th:errors="*{campo}"></div>
    </div>
    
    <button type="submit" class="btn btn-primary">Guardar</button>
</form>
```

---

## 📚 Archivos Modificados

### Backend:
- `entity/Cliente.java` ✅
- `entity/Mesa.java` ✅
- `entity/Reserva.java` ✅
- `config/MessageConfig.java` ✅ (nuevo)
- `resources/messages.properties` ✅ (nuevo)
- `resources/application.properties` ✅

### Frontend:
- `templates/clientes/formulario-cliente.html` ✅
- `templates/mesas/listar.html` ✅
- `templates/reservas/crear.html` ✅
- `templates/reservas/editar.html` ✅

---

## 🎓 Mejores Prácticas Aplicadas

1. ✅ Validación en múltiples capas (cliente y servidor)
2. ✅ Mensajes de error descriptivos y en español
3. ✅ Uso de Bootstrap 5 para UI consistente
4. ✅ JavaScript no intrusivo
5. ✅ Separación de configuración de mensajes
6. ✅ Validaciones reutilizables
7. ✅ Feedback visual inmediato
8. ✅ Accesibilidad (ARIA labels, roles)

---

## 🔧 Personalización

Para agregar nuevas validaciones:

1. **En la entidad:**
   ```java
   @NotBlank(message = "El campo no puede estar vacío")
   private String campo;
   ```

2. **En messages.properties:**
   ```properties
   NotBlank.entidad.campo=Mensaje personalizado
   ```

3. **En el formulario HTML:**
   ```html
   <input th:field="*{campo}" 
          th:classappend="${#fields.hasErrors('campo')} ? 'is-invalid'">
   <div class="invalid-feedback" th:errors="*{campo}"></div>
   ```

---

**Sistema de validación completo implementado y listo para producción! 🎉**
