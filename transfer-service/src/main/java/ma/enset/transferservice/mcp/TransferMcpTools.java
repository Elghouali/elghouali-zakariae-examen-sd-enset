package ma.enset.transferservice.mcp;

import ma.enset.transferservice.queries.entities.Transfer;
import ma.enset.transferservice.queries.dto.TransferListResponse;
import ma.enset.common.queries.*;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    public TransferMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Get all bank transfers with amounts and statuses")
    public List<Transfer> getAllTransfers() {

        return queryGateway.query(
            new GetAllTransfersQuery(),
            ResponseTypes.instanceOf(
                TransferListResponse.class)
        ).join().transfers();
    }

    @Tool(description = "Find a bank transfer using its ID")
    public Transfer getTransferById(
            @ToolParam(description = "Transfer identifier")
            String id) {

        return queryGateway.query(
            new GetTransferByIdQuery(id),
            ResponseTypes.instanceOf(Transfer.class)
        ).join();
    }
}
