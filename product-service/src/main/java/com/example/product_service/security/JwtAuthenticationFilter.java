package com.example.product_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import java.io.IOException;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;//it represent authnicated user identity and authorities
import org.springframework.security.core.authority.SimpleGrantedAuthority;//represent roles of authenticated user
import org.springframework.security.core.context.SecurityContextHolder;//store authnticated info about current request
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;//represent cryptographic key used to verify jwts
import java.nio.charset.StandardCharsets;//convert text into bytes consistently
import java.util.Collection;//reprsent group of role
import java.util.List;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final SecretKey secretKey;

    public JwtAuthenticationFilter(
            @Value("${jwt.secret-base64}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret));
    }

//    private final String secret="change-this-to-a-long-random-secret-key-123456789";//secret sting used to verify jwts signature
//    private final SecretKey secretKey= Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));//secret.getBytes(StandardCharsets.UTF_8) convert secret string into bytes
//    //Keys.hmacShaKeyFor create a cryptographic key for jwt signing and verification
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header=request.getHeader("authorization");
        if(header== null || !header.startsWith("Bearer ")){
            filterChain.doFilter(request,response);
            return;
        }
        String token=header.substring(7);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey).
                    build().parseSignedClaims(token).getPayload();
            String email = claims.getSubject();
            Object rolesObject = claims.get("roles");//this has custom role claims from jwt result is initially stored as object because jwt doesnt cofirm it is of java type
            if (!(rolesObject instanceof Collection<?> roles)) { //wheather the roleclaims is collection of role or not if yes then collection of roles stored in variable roles
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED, "Jwt roles are missing");
                return;

            }
            List<SimpleGrantedAuthority> authorities = roles.stream().filter(String.class::isInstance)//strem mean process each role and filter(String.class::isInstance) mean keeps only string
                    .map(String.class::cast) //convert each remaining item into strings
                    .map(SimpleGrantedAuthority::new).toList(); //create authority object for each role and convert into list [
//            new SimpleGrantedAuthority("ROLE_ADMIN"),
//                    new SimpleGrantedAuthority("ROLE_CUSTOMER")
//]
            if(email==null || email.isBlank()){
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED,"Invalid jwt claims");
                return;

            }
            var authentication=new UsernamePasswordAuthenticationToken(email,null,authorities);//authentication mean authenticated object
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));//this attached details derived from http request like ip address and session id
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }catch(Exception ex){
            SecurityContextHolder.clearContext();;
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,"Invalid or expired Jwt");
            return;
        }
        filterChain.doFilter(request,response);
    }


//    private final SecretKey secretKey;
//    public JwtAuthenticationFilter(@Value("${jwt.secret-base64}") String secret){
//        this.secretKey= Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
//    }

}
