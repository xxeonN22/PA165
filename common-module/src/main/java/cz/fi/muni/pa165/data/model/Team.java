package cz.fi.muni.pa165.data.model;

import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
@EqualsAndHashCode(of = "id")
public class Team implements Serializable {

    private UUID id;

    private String name;

    private Float budget;

    private Manager manager;

    private List<Player> players;

    private EuropeChampionsLeague league;
}