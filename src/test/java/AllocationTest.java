import it.tommasofloro.resource_allocation_backend.entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AllocationTest {
    @Test
    void aggiornamentoPercentualeERuolo() {
        //Arrange
        Direction direction = new Direction("TEC", "TECNOLOGICO");
        Function function = new Function("DEV", "Sviluppo", direction);
        TimeReport timeReport = new TimeReport(2026, 11, function);
        Resource resource = new Resource("Anna", "Rossi", "DEV", "001", function);
        ProcessNode processNode = new ProcessNode();
        Activity activity = new Activity("ACT-001", "Sviluppo Software", " ", processNode);

        BigDecimal percentualeAttuale = new BigDecimal("40");
        BigDecimal nuovaPercentuale = new BigDecimal("60");

        AllocationRole nuovoRuolo = AllocationRole.SUPPORTO;

        Allocation allocation = new Allocation(timeReport, resource, activity, percentualeAttuale, AllocationRole.REFERENTE);

        //Act
        allocation.updateDetails(nuovaPercentuale, nuovoRuolo);

        //Assert
        assertEquals(nuovoRuolo, allocation.getRole());
        assertEquals(nuovaPercentuale, allocation.getPercentage());
    }

    void main() {
        aggiornamentoPercentualeERuolo();
    }
}


