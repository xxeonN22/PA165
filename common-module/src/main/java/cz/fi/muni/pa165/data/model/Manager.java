package cz.fi.muni.pa165.data.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Entity
@DiscriminatorValue("MANAGER")
public class Manager extends User implements Serializable {

    @Column(name = "team_id")
    private Long teamId;
}