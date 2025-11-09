# SecurityFilterChain dans Spring Security

## 1. Qu'est-ce que SecurityFilterChain ?

`SecurityFilterChain` est une interface clé de Spring Security qui définit la chaîne de filtres de sécurité appliquée à chaque requête HTTP. 
Elle permet de configurer comment les requêtes sont sécurisées, authentifiées et autorisées.

## 2. Rôle dans l'architecture Spring Security

- Spring Security intercepte chaque requête HTTP via une série de filtres (ex : authentification, autorisation, gestion de session, CSRF, etc.).
- `SecurityFilterChain` détermine quels filtres sont appliqués et dans quel ordre.
- Plusieurs chaînes peuvent être définies pour différentes URL (ex : API vs interface web).

## 3. Définition d'une SecurityFilterChain

On définit généralement un bean dans une classe de configuration annotée `@Configuration`:

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        .formLogin(Customizer.withDefaults());
    return http.build();
}
```

- `HttpSecurity` permet de configurer les règles de sécurité (authentification, autorisation, etc.).
- `http.build()` retourne une instance de `SecurityFilterChain`.

## 4. Principales méthodes de configuration

- **authorizeHttpRequests** : définit les règles d'accès (qui peut accéder à quoi).
- **formLogin** : active l'authentification par formulaire.
- **httpBasic** : active l'authentification HTTP Basic.
- **csrf** : active/désactive la protection CSRF.
- **sessionManagement** : configure la gestion des sessions.
- **logout** : configure la déconnexion.

Exemple avancé
comment définir un bean SecurityFilterChain spécifique pour sécuriser les endpoints /api/** dans une application Spring Boot:


.securityMatcher("/api/**"): applique cette configuration uniquement aux URLs commençant par /api/.
.authorizeHttpRequests(...): définit les règles d’accès:
.requestMatchers("/api/public/**").permitAll(): tout le monde peut accéder à /api/public/** sans authentification.
.anyRequest().hasRole("ADMIN"): tout autre endpoint sous /api/** nécessite le rôle ADMIN.
.httpBasic(): active l’authentification HTTP Basic.
return http.build();: construit la chaîne de filtres.
Ce bean permet donc de séparer les accès publics et restreints sur l’API, en exigeant un rôle précis pour les endpoints sensibles.
```java
@Bean
SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
    http
        .securityMatcher("/api/**")
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/public/**").permitAll()
            .anyRequest().hasRole("ADMIN")
        )
        .httpBasic();
    return http.build();
}
```

## 5. Bonnes pratiques

- Toujours restreindre l'accès par défaut (`anyRequest().authenticated()` ou `denyAll()`).
- Utiliser plusieurs chaînes pour séparer les règles (ex : API REST vs UI).
- Désactiver les fonctionnalités inutiles (ex : CSRF pour les API stateless).
- Tester les règles d'accès avec différents rôles/utilisateurs.

## 6. Liens utiles

- [Documentation officielle Spring Security](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)
- [Guide de migration Spring Security 5.x → 6.x](https://docs.spring.io/spring-security/reference/migration/index.html)

---
## 6.1 Sécurisation d’une API REST (stateless)

Pour une API REST, il est recommandé d’utiliser une configuration stateless (sans session) et d’activer l’authentification HTTP Basic ou JWT:
```java
@Bean
SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
    http
        .securityMatcher("/api/**")
        .csrf(csrf -> csrf.disable()) // Pas de CSRF pour les API stateless
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/public/**").permitAll()
            .anyRequest().authenticated()
        )
        .httpBasic();
    return http.build();
}

```
À retenir: Pas de session, pas de CSRF, endpoints publics/privés bien séparés.
## 6.2 Séparation UI et API
On peut définir deux SecurityFilterChain: une pour l’interface utilisateur (formulaire) et une pour l’API (stateless):

```java
@Bean
SecurityFilterChain uiFilterChain(HttpSecurity http) throws Exception {
    http
        .securityMatcher("/ui/**")
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        .formLogin();
    return http.build();
}

@Bean
SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
    http
        .securityMatcher("/api/**")
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth.anyRequest().hasRole("API_USER"))
        .httpBasic();
    return http.build();
}

```
À retenir: On isole les règles de sécurité selon le type d’accès.
## 6.3 Endpoints publics et privés
Certains endpoints doivent être accessibles sans authentification (ex: /login, /register, /public), d’autres protégés:
```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/public/**", "/login", "/register").permitAll()
            .anyRequest().authenticated()
        )
        .formLogin();
    return http.build();
}

```
À retenir: Toujours lister explicitement les endpoints publics.

## 6.4 Gestion fine des rôles et permissions
On peut restreindre l’accès à certains endpoints selon le rôle ou l’autorité de l’utilisateur:

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
            .anyRequest().authenticated()
        )
        .formLogin();
    return http.build();
}

```
À retenir: Utiliser hasRole, hasAnyRole, hasAuthority pour une gestion fine.

## 6.5 Priorité et ordre des SecurityFilterChain
Si plusieurs chaînes sont définies, Spring Security les applique dans l’ordre de déclaration (ou via l’annotation @Order). La première qui correspond à la requête est utilisée.

```java
@Bean
@Order(1)
SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception { ... }

@Bean
@Order(2)
SecurityFilterChain uiFilterChain(HttpSecurity http) throws Exception { ... }

```
À retenir: Toujours contrôler l’ordre pour éviter des conflits de règles.

# Conclusion
**Résumé** : `SecurityFilterChain` est le point central de la configuration de la sécurité HTTP dans Spring Security. Il permet de définir précisément comment chaque requête est traitée, authentifiée et autorisée, en s'appuyant sur la puissance et la flexibilité de la chaîne de filtres de Spring Security.
