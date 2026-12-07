package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.model.PromoCode;

import java.util.Optional;

public class PromoCodeRepository extends JdbcRepository {

    private static final RowMapper<PromoCode> MAPPER = rs -> new PromoCode(
            rs.getString("code"), rs.getInt("discount_percent"), rs.getDouble("min_amount"),
            toDate(rs.getString("expiry_date")));

    public PromoCodeRepository(Database database) {
        super(database);
    }

    public PromoCode save(PromoCode promo) {
        update("INSERT INTO promo_codes(code, discount_percent, min_amount, expiry_date) VALUES (?,?,?,?)",
                promo.code(), promo.discountPercent(), promo.minAmount(), promo.expiryDate());
        return promo;
    }

    public Optional<PromoCode> findByCode(String code) {
        return queryOne("SELECT * FROM promo_codes WHERE upper(code) = upper(?)", MAPPER, code);
    }
}
