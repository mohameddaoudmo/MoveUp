@Composable
fun MatchDetailsContent(
    match: Match,
    gameId: String,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
    ) {
        // 1. Image Pager & Thumbnails
        ImageGallerySection(gameId = gameId, images = match.playground.images)

        // 2. Main Content Body
        Column(modifier = Modifier.padding(16.dp)) {
            
            // Title & Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Text(
                        text = match.playground.name,
                        fontSize = 14.sp,
                        color = TextGray
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, PrimaryBlue),
                    color = Color.Transparent
                ) {
                    Text(
                        text = "Public",
                        color = PrimaryBlue,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Organizer Row
            OrganizerRow(
                organizerName = "${match.organizer.firstName} ${match.organizer.lastName}",
                organizerImage = match.organizer.image
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Date Time Card
            DateTimeCard(
                date = match.date,
                startTime = match.startTime,
                endTime = match.endTime
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Attendees
            AttendeesRow(
                playersCount = match.playersCount,
                playersPerSide = match.playersPerSide,
                players = match.players
            )

            Spacer(modifier = Modifier.height(24.dp))

            // About Section (Expandable)
            ExpandableAboutSection(about = match.about)

            Spacer(modifier = Modifier.height(24.dp))

            // Info List (Location, type, etc)
            InfoItem(
                icon = Icons.Default.LocationOn,
                iconBg = LightBlueBg,
                title = match.playground.name,
                subtitle = match.playground.address,
                hasArrow = true
            )
            InfoItem(
                icon = Icons.Default.SportsSoccer,
                iconBg = LightBlueBg,
                title = "${match.playersPerSide}-a-Side",
                subtitle = match.playground.grassType
            )
            InfoItem(
                icon = Icons.Default.Person,
                iconBg = LightBlueBg,
                title = "Gender",
                subtitle = match.gender?.capitalize(Locale.ROOT) ?: "Mixed"
            )
            InfoItem(
                icon = Icons.Default.AttachMoney,
                iconBg = LightBlueBg,
                title = "Price",
                subtitle = "$ ${match.price} Per Player"
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Refund Policy
            RefundPolicyCard()
            
            // Extra space for scrolling above bottom bar
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
