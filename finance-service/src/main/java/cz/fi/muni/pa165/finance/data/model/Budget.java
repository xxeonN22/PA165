package cz.fi.muni.pa165.finance.data.model;

import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "id")
public class Budget implements Serializable {

    private UUID id;

    private UUID teamId;

    private Float amount;
}