package com.app.sqlvisualizer_core_api.domain.analysis.parser;

import org.apache.calcite.avatica.util.Casing;
import org.apache.calcite.avatica.util.Quoting;
import org.apache.calcite.config.Lex;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.calcite.sql.parser.SqlParser;
import org.springframework.stereotype.Component;

@Component
public class DialectSqlParser {

    public SqlNode parse(String sql, String dialect) throws SqlParseException {
        SqlParser.Config config = switch (dialect.toLowerCase()) {
            case "mysql" -> SqlParser.config().withLex(Lex.MYSQL);
            case "postgresql" -> SqlParser.config()
                    .withQuoting(Quoting.DOUBLE_QUOTE)
                    .withUnquotedCasing(Casing.TO_LOWER)
                    .withQuotedCasing(Casing.UNCHANGED);
            case "oracle" -> SqlParser.config().withLex(Lex.ORACLE);
            case "sqlserver" -> SqlParser.config().withLex(Lex.SQL_SERVER);
            default -> SqlParser.Config.DEFAULT;
        };

        SqlParser parser = SqlParser.create(sql, config);
        return parser.parseQuery();
    }
}
