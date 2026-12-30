package ClientManagement;

//Representerar ett state som agenten kan finna sig i
public record AiState(
    boolean dangerLeft,
    boolean dangerRight,
    boolean dangerStraight,
    FoodDirection foodDirection
) {}

