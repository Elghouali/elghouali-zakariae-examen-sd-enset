package ma.enset.beneficiaryservice.mcp;

import ma.enset.beneficiaryservice.queries.entities.Beneficiary;
import ma.enset.beneficiaryservice.queries.dto.BeneficiaryListResponse;
import ma.enset.common.queries.*;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Get all registered bank beneficiaries")
    public List<Beneficiary> getAllBeneficiaries() {

        return queryGateway.query(
            new GetAllBeneficiariesQuery(),
            ResponseTypes.instanceOf(
                BeneficiaryListResponse.class)
        ).join().beneficiaries();
    }

    @Tool(description = "Find a beneficiary using its ID")
    public Beneficiary getBeneficiaryById(
            @ToolParam(description = "Beneficiary identifier")
            String id) {

        return queryGateway.query(
            new GetBeneficiaryByIdQuery(id),
            ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
    }
}
