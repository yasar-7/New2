            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
              modifier = Modifier.graphicsLayer { translationY = itemLift }
            ) {
              Box(contentAlignment = Alignment.Center) {
                this@Column.AnimatedVisibility(
                  visible = selected,
                  enter = fadeIn(tween(220)) + scaleIn(
                    initialScale = 0.55f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.5f)
                  ),
                  exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.55f, animationSpec = tween(140))
                ) {
                  Box(
                    modifier = Modifier
                      .size(34.dp)
                      .clip(CircleShape)
                      .background(
                        Brush.radialGradient(
                          colors = listOf(