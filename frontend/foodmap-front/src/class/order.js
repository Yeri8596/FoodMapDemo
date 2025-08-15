export default class Order {
    constructor(orderId, memberId, productId, orderTime,
        orderTotalAmount, orderNotes, status, pickupDate, pickupTime, active) {
        this.orderId = orderId;
        this.memberId = memberId;
        this.productId = productId;
        this.orderTime = orderTime;
        this.orderTotalAmount = orderTotalAmount;
        this.orderNotes = orderNotes;
        this.status = status;
        this.pickupDate = pickupDate;
        this.pickupTime = pickupTime;
        // this.active = active
    }
}