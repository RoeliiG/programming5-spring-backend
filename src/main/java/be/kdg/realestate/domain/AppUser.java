package be.kdg.realestate.domain;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// Application user and Spring Security principal; linked one-to-one to an Agent or a Buyer.
@Entity
@Table(name = "app_users")
public class AppUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false, length = 100)
    private String username;

    @Column(nullable = false,length = 60)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // null for ADMIN/BUYER users
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", unique = true)
    private Agent agent;

    // null for ADMIN/AGENT users
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", unique = true)
    private Buyer buyer;

    public AppUser() {}

    public AppUser(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // --- UserDetails contract ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override public String getPassword()  { return password; }
    @Override public String getUsername()  { return username; }

    // Lock/expire logic — keep true unless you need account management
    @Override public boolean isAccountNonExpired()  { return true; }
    @Override public boolean isAccountNonLocked()   { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()            { return true; }

    // --- Getters / Setters ---
    public int getId()       { return id; }
    public Role getRole()    { return role; }
    public Agent getAgent()  { return agent; }
    public Buyer getBuyer()  { return buyer; }

    public void setPassword(String password) { this.password = password; }
    public void setAgent(Agent agent)        { this.agent = agent; }
    public void setBuyer(Buyer buyer)        { this.buyer = buyer; }
}