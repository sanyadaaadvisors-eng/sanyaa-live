package com.sanyaa.live.data.repository

import com.sanyaa.live.data.model.*

object MockData {

    val categories = listOf(
        Category("kurtas", "Kurtas & Sets", "👗"),
        Category("sarees", "Sarees", "🥻"),
        Category("dresses", "Dresses", "👘"),
        Category("tops", "Tops & Tunics", "👚"),
        Category("lehengas", "Lehengas", "✨"),
        Category("accessories", "Accessories", "💍"),
        Category("bags", "Bags", "👜"),
        Category("footwear", "Footwear", "👠")
    )

    val banners = listOf(
        Banner("b1", "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=800", "New Festive Collection", "Up to 40% Off", "Explore"),
        Banner("b2", "https://images.unsplash.com/photo-1594938298603-c8148c4b19e6?w=800", "Summer Essentials", "Breezy styles for every occasion", "Shop Now"),
        Banner("b3", "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=800", "LIVE SALE Today 6PM", "Watch live & grab exclusive deals", "Join Live")
    )

    val products = listOf(
        Product(
            id = "p1",
            name = "Floral Embroidered Anarkali Kurta",
            brand = "Sanyaa",
            price = 1299.0,
            originalPrice = 2199.0,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600"
            ),
            category = "kurtas",
            sizes = listOf("XS", "S", "M", "L", "XL", "XXL"),
            colors = listOf("#E91E8C", "#FF6B9D", "#FFFFFF"),
            description = "Elegant floral embroidered Anarkali kurta crafted from premium cotton blend. Perfect for festive occasions and casual outings. Features intricate threadwork and a flattering silhouette.",
            stock = 12,
            rating = 4.5f,
            reviewCount = 234,
            isTrending = true,
            tags = listOf("festive", "embroidered", "kurta")
        ),
        Product(
            id = "p2",
            name = "Printed Georgette Saree",
            brand = "Sanyaa",
            price = 2499.0,
            originalPrice = 3999.0,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1622201858580-3b07f0f4497e?w=600",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600"
            ),
            category = "sarees",
            sizes = listOf("Free Size"),
            colors = listOf("#C2185B", "#880E4F", "#F8BBD9"),
            description = "Stunning printed georgette saree with elegant border work. Comes with an unstitched blouse piece. Light weight and comfortable for all-day wear.",
            stock = 8,
            rating = 4.7f,
            reviewCount = 189,
            isNew = true,
            tags = listOf("georgette", "saree", "printed")
        ),
        Product(
            id = "p3",
            name = "Boho Midi Wrap Dress",
            brand = "Sanyaa",
            price = 999.0,
            originalPrice = 1799.0,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=600",
                "https://images.unsplash.com/photo-1539109136881-3be0616acf4b?w=600"
            ),
            category = "dresses",
            sizes = listOf("S", "M", "L", "XL"),
            colors = listOf("#FF8A65", "#FFAB91", "#FFF3E0"),
            description = "Breezy boho-chic midi wrap dress with floral print. Perfect for brunches, vacations, and casual days out. Made from soft rayon fabric.",
            stock = 20,
            rating = 4.3f,
            reviewCount = 312,
            isTrending = true,
            tags = listOf("boho", "dress", "casual")
        ),
        Product(
            id = "p4",
            name = "Pearl Choker Necklace Set",
            brand = "Sanyaa Jewels",
            price = 499.0,
            originalPrice = 899.0,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?w=600",
                "https://images.unsplash.com/photo-1611085583191-a3b181a88401?w=600"
            ),
            category = "accessories",
            sizes = listOf("Free Size"),
            colors = listOf("#FFFFFF", "#F5F5DC", "#FFD700"),
            description = "Elegant faux pearl choker necklace set with matching earrings. Versatile piece that elevates any outfit from casual to festive.",
            stock = 35,
            rating = 4.6f,
            reviewCount = 567,
            isNew = true,
            tags = listOf("jewelry", "pearl", "necklace")
        ),
        Product(
            id = "p5",
            name = "Bandhani Lehenga Choli",
            brand = "Sanyaa",
            price = 3999.0,
            originalPrice = 6499.0,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"
            ),
            category = "lehengas",
            sizes = listOf("S", "M", "L", "XL"),
            colors = listOf("#E91E8C", "#9C27B0", "#FF5722"),
            description = "Traditional Bandhani lehenga choli set with mirror work embellishments. Includes fully flared lehenga, choli, and dupatta. Perfect for weddings and celebrations.",
            stock = 5,
            rating = 4.9f,
            reviewCount = 98,
            isTrending = true,
            tags = listOf("lehenga", "wedding", "festive")
        ),
        Product(
            id = "p6",
            name = "Linen Straight Kurta",
            brand = "Sanyaa Basics",
            price = 699.0,
            originalPrice = 1199.0,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1532453288672-3a17ac36f3ef?w=600"
            ),
            category = "kurtas",
            sizes = listOf("XS", "S", "M", "L", "XL", "XXL", "3XL"),
            colors = listOf("#F5F5DC", "#E8D5B7", "#D7CCC8"),
            description = "Minimalist linen straight kurta with subtle texture. Comfortable and breathable for everyday wear. Pairs beautifully with palazzos or jeans.",
            stock = 50,
            rating = 4.2f,
            reviewCount = 445,
            tags = listOf("linen", "casual", "everyday")
        ),
        Product(
            id = "p7",
            name = "Sequin Evening Clutch",
            brand = "Sanyaa Bags",
            price = 799.0,
            originalPrice = 1299.0,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=600"
            ),
            category = "bags",
            sizes = listOf("One Size"),
            colors = listOf("#FFD700", "#C0C0C0", "#E91E8C"),
            description = "Glamorous sequin evening clutch bag. Compact yet roomy with a detachable chain strap. Perfect for parties and special occasions.",
            stock = 18,
            rating = 4.4f,
            reviewCount = 123,
            isNew = true,
            tags = listOf("clutch", "evening", "party")
        ),
        Product(
            id = "p8",
            name = "Block Heel Ethnic Sandals",
            brand = "Sanyaa Footwear",
            price = 1199.0,
            originalPrice = 1999.0,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1543163521-1bf539c55dd2?w=600"
            ),
            category = "footwear",
            sizes = listOf("36", "37", "38", "39", "40", "41"),
            colors = listOf("#C9A84C", "#8B4513", "#000000"),
            description = "Embellished block heel sandals with traditional juttie-inspired design. Comfortable for long wear with cushioned insole. Perfect for ethnic outfits.",
            stock = 15,
            rating = 4.5f,
            reviewCount = 201,
            isTrending = true,
            tags = listOf("sandals", "ethnic", "heels")
        )
    )

    val liveSessions = listOf(
        LiveSession(
            id = "ls1",
            title = "Festive Collection LIVE SALE 🎉",
            hostName = "Priya from Sanyaa",
            hostAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200",
            facebookLiveUrl = "https://www.facebook.com/sanyaa.live",
            viewerCount = 1243,
            isActive = true,
            currentProductId = "p1",
            featuredProductIds = listOf("p1", "p5", "p2", "p4"),
            startedAt = System.currentTimeMillis() - 1800000,
            offer = LiveOffer(
                description = "LIVE EXCLUSIVE: Extra 15% Off",
                discountPercent = 15,
                expiresAt = System.currentTimeMillis() + 3600000,
                code = "LIVEEXCLUSIVE15"
            )
        )
    )
}
