package com.study.shop.domain.Item.entity;

import com.study.shop.domain.Item.dto.UpdateItemRequestDto;
import com.study.shop.domain.Item.exception.InvalidAccessException;
import com.study.shop.domain.category.entity.Category;
import com.study.shop.domain.category.entity.CategoryItem;
import com.study.shop.domain.member.entity.Member;
import com.study.shop.domain.order.exception.StockNotEnoughException;
import com.study.shop.global.enums.InstrumentCategory;
import com.study.shop.global.enums.ItemStatus;
import com.study.shop.global.enums.TradeType;
import com.study.shop.global.util.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@SQLDelete(sql = "update item set deleted_at = NOW() where id = ?")
@SQLRestriction("deleted_at is NULL")
public class Item extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    //    private String brand;
    private String description;

    private int stock;
    private int price;
    private boolean used;
    private ItemStatus itemStatus;

    // 생성 이후 변경 불가 (setter, 수정 DTO 없음). 기본값은 create()에서 C2C로 보장
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private TradeType tradeType;

//    @Version
    private int version;

    @OneToMany(mappedBy = "item")
    private List<CategoryItem> categoryItems = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member seller;

    public void addCategory(Category category) {
        CategoryItem categoryItem = CategoryItem.builder()
                .category(category)
                .item(this)
                .build();
        if (!this.categoryItems.contains(categoryItem)) {
            this.categoryItems.add(categoryItem);
            category.getCategoryItems().add(categoryItem);
        }
    }

    public void removeCategory(Category category) {
        categoryItems.removeIf(ci -> ci.getCategory().equals(category));
        category.getCategoryItems().removeIf(ci -> ci.getCategory().equals(this));
    }

    void assignMember(Member member) {
        this.seller = member;
        member.getItems().add(this);
    }

    public void validateOrderable() {
        if (!this.itemStatus.equals(ItemStatus.ON_SALE)) {
            throw InvalidAccessException.notOrderable(this.itemStatus);
        }
    }

    public void validateChattable() {
        if (this.tradeType != TradeType.C2C) {
            throw InvalidAccessException.notChattableTradeType();
        }
        if (this.itemStatus != ItemStatus.ON_SALE) {
            throw InvalidAccessException.notChattableStatus(this.itemStatus);
        }
    }

    // 일반 사용자 상품 등록: 항상 C2C
    public static Item create(Member seller, String name, String description, int stock, int price, boolean used) {
        return createWith(seller, name, description, stock, price, used, TradeType.C2C);
    }

    // 관리자 상품 등록 전용: B2C
    public static Item createB2c(Member seller, String name, String description, int stock, int price, boolean used) {
        return createWith(seller, name, description, stock, price, used, TradeType.B2C);
    }

    private static Item createWith(Member seller, String name, String description, int stock, int price, boolean used, TradeType tradeType) {
        Item item = Item.builder()
                .name(name)
                .description(description)
                .stock(stock)
                .price(price)
                .used(used)
                .itemStatus(ItemStatus.ON_SALE)
                .tradeType(tradeType)
                .build();
        item.assignMember(seller);

        return item;
    }

    public void update(UpdateItemRequestDto requestDto) {
        validateStatusChange(requestDto.getStatus());

        this.name = requestDto.getName();
        this.description = requestDto.getDescription();
        this.price = requestDto.getPrice();
        this.used = requestDto.isUsed();

        if (requestDto.getStock() != null) {
            this.stock = requestDto.getStock();
        }

        if (requestDto.getStatus() != null) {
            this.itemStatus = requestDto.getStatus();
        }

        syncStatusWithStock();
    }

    // RESERVED 진입/이탈은 채팅방 거래 확정(reserve())으로만 가능 → 상품과 채팅방 상태 불일치 방지
    private void validateStatusChange(ItemStatus requested) {
        if (requested == null || requested == this.itemStatus) {
            return;
        }
        if (requested == ItemStatus.RESERVED || this.itemStatus == ItemStatus.RESERVED) {
            throw InvalidAccessException.reservedStatusLocked();
        }
    }

    private void syncStatusWithStock() {
        if (itemStatus == ItemStatus.HIDDEN || itemStatus == ItemStatus.RESERVED)
            return;
        itemStatus = (stock == 0) ? ItemStatus.SOLD_OUT : ItemStatus.ON_SALE;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("복구 수량은 1 이상이어야 합니다.");
        }

        this.stock += quantity;

        if (this.itemStatus == ItemStatus.SOLD_OUT)
            this.itemStatus = ItemStatus.ON_SALE;
    }

    public void removeStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("차감 수량은 1 이상이어야 합니다.");
        }

        this.stock -= quantity;

        if (stock < 0)
            throw new StockNotEnoughException(this.id);
        if (stock == 0)
            this.itemStatus = ItemStatus.SOLD_OUT;
    }

    public void reserve() {
        if (this.itemStatus != ItemStatus.ON_SALE) {
            throw InvalidAccessException.notReservable(this.itemStatus);
        }
        this.itemStatus = ItemStatus.RESERVED;
    }
}
