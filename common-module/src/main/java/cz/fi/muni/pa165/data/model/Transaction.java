package cz.fi.muni.pa165.data.model;

import cz.fi.muni.pa165.data.enums.TransferType;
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
public class Transaction implements Serializable {

    private UUID id;

    private Player player;

    private Team fromTeam;

    private Team toTeam;

    private Float amount;

    private TransferType transferType;
}