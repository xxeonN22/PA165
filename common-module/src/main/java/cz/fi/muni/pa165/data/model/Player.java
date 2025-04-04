package cz.fi.muni.pa165.data.model;

import cz.fi.muni.pa165.data.enums.PlayerPosition;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
@EqualsAndHashCode(of = "id")
public class Player implements Serializable {

    private UUID id;

    private String firstName;

    private String lastName;

    private Team team;

    private Float marketValue;

    private PlayerPosition position;

    private int strength;
}