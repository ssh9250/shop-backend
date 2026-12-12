package com.study.shop.domain.Item.entity;

import com.study.shop.domain.Item.dto.UpdateItemRequestDto;
import com.study.shop.domain.Item.exception.InvalidAccessException;
import com.study.shop.domain.category.entity.Category;
import com.study.shop.domain.category.entity.CategoryItem;
import com.study.shop.domain.member.entity.Member;
import com.study.shop.domain.order.exception.StockNotEnoughException;
import com.study.shop.global.enums.InstrumentCategory;
import com.study.shop.global.enums.ItemStatus;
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

    public static Item create(Member seller, String name, String description, int stock, int price, boolean used) {
        Item item = Item.builder()
                .name(name)
                .description(description)
                .stock(stock)
                .price(price)
                .used(used)
                .itemStatus(ItemStatus.ON_SALE)
                .build();
        item.assignMember(seller);

        return item;
    }

    public void update(UpdateItemRequestDto requestDto) {
        this.name = requestDto.getName();
        this.description = requestDto.getDescription();
        this.price = requestDto.getPrice();
        this.used = requestDto.isUsed();
        this.itemStatus = requestDto.getStatus();

        if (requestDto.getStock() != null) {
            this.stock = requestDto.getStock();
        }

        if (requestDto.getStatus() != null) {
            this.itemStatus = requestDto.getStatus();
        }

        syncStatusWithStock();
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
        this.itemStatus = ItemStatus.RESERVED;
    }
}
