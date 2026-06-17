
Protocolo OAuth2 (complementario a Usuario+Contraseña)

Añadir a *pom.xml*:
```xml
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

**¿Qué vamos a hacer aquí?**
1. Operación de *login* en el controlador REST -> emite token JWT
2. Filtro de autorización (*JwtRequestFilter*)
3. La configuración de seguridad de Spring: *SecurityConfig*


#### Operación login (REST)

#### Filtro JwtRequestFilter

Precede al controlador REST:

```java
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

	protected void doFilterInternal(HttpServletRequest request,
		HttpServletResponse response, // lo que devuelve si no pasa el filtro
		FilterChain chain) throws IOException, ServletException {
	
		// Comprueba que la petición lleve el token JWT y lo valida ...
		
		
		// Establece el contexto de seguridad
		ArrayList<GrantedAuthority> authorities 
			= new ArrayList<GrantedAuthority>();
		for (String rol : roles)
			authorities.add(new SimpleGrantedAuthority(rol));
		
		UsernamePasswordAuthenticationToken auth =
			new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities); // null correspondería a la contraseña (no va en el token)
	
		SecurityContextHolder.getContext().setAuthentication(auth); // se establecen las credenciales
		
		// Si todo va bien, pasa al siguiente filtro
		chain.doFilter(request, response);
	}
}
```

Si hay algún problema en la autorización -> se establece el Response y no pasa al siguiente filtro.

#### Configuración de seguridad SecurityConfig

```java
@Configuration
// @EnableGlobalMethodSecurity(prePostEnabled = true) // -> para la opción 2
public class SecurityConfig extends WebSecurityConfigurerAdapter {

	@Autowired
	private JwtRequestFilter authenticationRequestFilter;
	
	@Override
	public void configure(HttpSecurity httpSecurity) throws Exception {
	
		// Configuración de seguridad
		httpSecurity.csrf().disable().httpBasic().disable()
			.authorizeRequests()
			.antMatchers("/auth/**").permitAll()
			.antMatchers("/productos/**").authenticated() // ojo! productos
			//.antMatchers("/productos").hasAuthority("ADMIN")   // para comprobar el rol (opción 1) , la opción 2 se coloca en el endpoint
			// .anyRequest().authenticated()
			.and()
			.sessionManagement()
			.sessionCreationPolicy(SessionCreationPolicy.STATELESS);

		// Añade el filtro de autenticación a la configuración
		httpSecurity.addFilterBefore(
			this.authenticationRequestFilter, // antes que Usuario+Contraseña
			UsernamePasswordAuthenticationFilter.class);
	}
}
```
