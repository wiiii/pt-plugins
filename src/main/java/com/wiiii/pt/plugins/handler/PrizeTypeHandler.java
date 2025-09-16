package com.wiiii.pt.plugins.handler;

import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PrizeTypeHandler extends BaseTypeHandler<PrizeTypeEnum> {

    private static final Logger logger = LoggerFactory.getLogger(PrizeTypeHandler.class);

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, PrizeTypeEnum parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.getCode());
    }

    @Override
    public PrizeTypeEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
        logger.info("Entering getNullableResult with columnName: {}", columnName);
        String value = rs.getString(columnName);
        if (value == null) {
            return null;
        }
        for (PrizeTypeEnum status : PrizeTypeEnum.values()) {
            if (status.getCode().equals(value)) {
                return status;
            }
        }
        return null;
    }

    @Override
    public PrizeTypeEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        logger.info("Entering getNullableResult with columnIndex: {}", columnIndex);
        String value = rs.getString(columnIndex);
        if (value == null) {
            return null;
        }
        for (PrizeTypeEnum status : PrizeTypeEnum.values()) {
            if (status.getCode().equals(value)) {
                return status;
            }
        }
        return null;
    }

    @Override
    public PrizeTypeEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        logger.info("Entering getNullableResult with columnIndex: {}", columnIndex);
        String value = cs.getString(columnIndex);
        if (value == null) {
            return null;
        }
        for (PrizeTypeEnum status : PrizeTypeEnum.values()) {
            if (status.getCode().equals(value)) {
                return status;
            }
        }
        return null;
    }
}
