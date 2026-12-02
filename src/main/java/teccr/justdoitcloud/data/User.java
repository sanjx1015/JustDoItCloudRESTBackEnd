package teccr.justdoitcloud.data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Data
@Table("users")
public class User implements UserDetails {
    @Id
    @Column("id")
    private Long id;
    @Column("user_name")
    private String username;
    @Column("name")
    private String name;
    @Column("email")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Column("type")
    private Type type;

    @JsonIgnore // No incluir esta propiedad en las respuestas JSON de la API
    @Transient
    private List<Task> tasks;
    @Column("created_at")
    private LocalDateTime createdAt;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + type.name()));
    }

    public enum Type {
        ADMIN,
        REGULAR
    }



    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }
}
