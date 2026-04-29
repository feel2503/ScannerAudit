package com.pointmobile.scanneraudit.entity.repository;


import com.pointmobile.scanneraudit.entity.QTerminalLog;
import com.pointmobile.scanneraudit.entity.TerminalLog;
import com.pointmobile.scanneraudit.rest.dto.ScanResultCondition;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.SimplePath;
import com.querydsl.core.types.dsl.StringExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CustomRepository {
    @PersistenceContext
    private EntityManager em;

    private BooleanExpression containValue(Optional<String> search, StringExpression value) {
        if (search == null) {
            return null;
        }
        return search.map(x -> value.containsIgnoreCase(x)).orElse(null);
    }

    public Page<TerminalLog> getScanResultList(Pageable pageable, ScanResultCondition condition) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(em);
        QTerminalLog qTerminalLog = QTerminalLog.terminalLog;

        QueryResults<TerminalLog> results =
                queryFactory
                        .selectFrom(qTerminalLog)
                        .distinct()
                        .where(
                                resultSearch(qTerminalLog, condition)
                        )
                        .orderBy(getResultOrder(pageable.getSort(), qTerminalLog))
                        .offset(pageable.getOffset())
                        .limit(pageable.getPageSize())
                        .fetchResults();

        long total = results.getTotal();
        List<TerminalLog> appList = results.getResults();
        return new PageImpl<>(appList, pageable, total);
    }

    private OrderSpecifier<?>[] getResultOrder(Sort sorts, QTerminalLog qTerminalLog){
        return sorts.toList().stream().map(x ->{
            Order order = x.getDirection().name() == "ASC"? Order.ASC : Order.DESC;
            SimplePath<Object> filedPath = Expressions.path(Object.class, qTerminalLog, x.getProperty());
            return new OrderSpecifier(order, filedPath);
        }).toArray(OrderSpecifier[]::new);
    }

    private Predicate resultSearch(QTerminalLog qTerminalLog, ScanResultCondition condition)
    {
        BooleanExpression result = null;
        if (condition.getModel() != null) {
            BooleanExpression expression = containValue(condition.getModel(), qTerminalLog.model);
            if (result == null)
                result = expression;
            else
                result = result.or(expression);
        }

        if (condition.getTerminalSn() != null) {
            BooleanExpression expression = containValue(condition.getTerminalSn(), qTerminalLog.terminalSn);
            if (result == null)
                result = expression;
            else
                result = result.or(expression);
        }

        return result;
    }

}
