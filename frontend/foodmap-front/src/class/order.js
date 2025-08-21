export default class Order {
    constructor({ memberId, storeId,
        orderNotes, pickupDate, pickupTime, orderDetails }) {

        this.memberId = memberId;
        this.storeId = storeId;
        this.orderTime = new Date().toISOString(); //自動生成時間
        this.pickupDate = pickupDate;
        this.pickupTime = pickupTime;
        this.orderNotes = orderNotes;
        this.orderDetails = orderDetails.map(item => ({
            productId: item.productId,
            quantity: item.quantity
        }));


    }
}