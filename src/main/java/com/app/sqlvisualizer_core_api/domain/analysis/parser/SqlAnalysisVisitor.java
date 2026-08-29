package com.app.sqlvisualizer_core_api.domain.analysis.parser;

import com.app.sqlvisualizer_core_api.domain.analysis.dto.*;
import lombok.Getter;
import org.apache.calcite.sql.*;
import org.apache.calcite.sql.util.SqlBasicVisitor;

import java.util.ArrayList;
import java.util.List;

@Getter
public class SqlAnalysisVisitor extends SqlBasicVisitor<Void> {

    private final List<TableNodeDTO> tables = new ArrayList<>();
    private final List<JoinEdgeDTO> joins = new ArrayList<>();
    private final List<CteDTO> ctes = new ArrayList<>();
    private final SqlMetricsDTO metrics = new SqlMetricsDTO();
    private final List<QueryFieldDTO> mainQueryFields = new ArrayList<>();

    @Override
    public Void visit(SqlCall call) {
        // Using Java 26 pattern matching for switch (as per documentation)
        return switch (call) {
            case SqlSelect select -> processSelect(select);
            case SqlJoin join -> processJoin(join);
            case SqlWith with -> processWith(with);
            case SqlBasicCall basicCall -> processBasicCall(basicCall);
            default -> super.visit(call);
        };
    }

    private Void processSelect(SqlSelect select) {
        metrics.setSelectFields(metrics.getSelectFields() + select.getSelectList().size());
        if (select.getWhere() != null) metrics.setWhere(metrics.getWhere() + 1);
        if (select.getGroup() != null) metrics.setGroupBy(metrics.getGroupBy() + select.getGroup().size());
        if (select.getHaving() != null) metrics.setHaving(metrics.getHaving() + 1);

        // Process FROM clause
        if (select.getFrom() != null) {
            select.getFrom().accept(this);
        }

        // Process Select List for main query fields (simplified)
        for (SqlNode node : select.getSelectList()) {
            mainQueryFields.add(QueryFieldDTO.builder()
                    .field(node.toString())
                    .type("expression")
                    .build());
        }

        return null;
    }

    private Void processJoin(SqlJoin join) {
        metrics.setJoinCount(metrics.getJoinCount() + 1);
        
        String joinType = join.getJoinType().name();
        String condition = join.getCondition() != null ? join.getCondition().toString() : "";

        // Extract source and target (simplified)
        String source = join.getLeft().toString();
        String target = join.getRight().toString();

        joins.add(JoinEdgeDTO.builder()
                .id("join_" + joins.size())
                .source(source)
                .target(target)
                .joinType(joinType)
                .condition(condition)
                .build());

        join.getLeft().accept(this);
        join.getRight().accept(this);
        return null;
    }

    private Void processWith(SqlWith with) {
        metrics.setCteCount(metrics.getCteCount() + with.withList.size());
        for (SqlNode node : with.withList) {
            SqlWithItem item = (SqlWithItem) node;
            ctes.add(CteDTO.builder()
                    .name(item.name.toString())
                    .body(item.query.toString())
                    .build());
        }
        with.body.accept(this);
        return null;
    }

    private Void processBasicCall(SqlBasicCall call) {
        metrics.setOperationAndFunctionCount(metrics.getOperationAndFunctionCount() + 1);
        return super.visit(call);
    }

    @Override
    public Void visit(SqlIdentifier id) {
        // Assume identifier in FROM clause is a table
        tables.add(TableNodeDTO.builder()
                .id("table_" + id.toString())
                .name(id.toString())
                .build());
        return null;
    }
}
