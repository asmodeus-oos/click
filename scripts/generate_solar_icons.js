const fs = require('fs');
const path = require('path');

const baseDir = path.join(__dirname, '../node_modules/.pnpm/@solar-icons+static@2.3.2/node_modules/@solar-icons/static/dist/icons/linear');

const iconMap = {
  Alarm: 'alarm.svg',
  Clock: 'clock-circle.svg',
  Stopwatch: 'stopwatch.svg',
  Hourglass: 'hourglass.svg',
  Settings: 'settings.svg',
  Add: 'add-circle.svg',
  Sun: 'sun.svg',
  Moon: 'moon.svg',
  Trash: 'trash-bin-trash.svg',
  Edit: 'pen.svg',
  Repeat: 'repeat.svg',
  Volume: 'volume-loud.svg',
  Vibration: 'smartphone-vibration.svg',
  Snooze: 'alarm-sleep.svg',
  Bell: 'bell.svg',
  Search: 'magnifier.svg',
  Close: 'close-circle.svg',
  Check: 'check-circle.svg',
  ChevronLeft: 'alt-arrow-left.svg',
  ChevronRight: 'alt-arrow-right.svg',
  DragHandle: 'sort.svg',
  Location: 'map-point.svg',
  Play: 'play.svg',
  Pause: 'pause.svg',
  Stop: 'stop.svg',
  Restart: 'restart.svg',
  Flag: 'flag.svg',
  Share: 'share.svg',
  Sort: 'sort.svg',
  Shield: 'shield-check.svg'
};

function circleToPath(cx, cy, r) {
  const x = parseFloat(cx);
  const y = parseFloat(cy);
  const radius = parseFloat(r);
  // Two semicircles
  return `M ${x - radius} ${y} a ${radius} ${radius} 0 1 0 ${2 * radius} 0 a ${radius} ${radius} 0 1 0 ${-2 * radius} 0`;
}

function parseSvg(content) {
  const paths = [];
  const pathRegex = /<path[^>]*d="([^"]+)"/g;
  let match;
  while ((match = pathRegex.exec(content)) !== null) {
    paths.push(match[1]);
  }

  const circleRegex = /<circle[^>]*cx="([^"]+)"[^>]*cy="([^"]+)"[^>]*r="([^"]+)"/g;
  while ((match = circleRegex.exec(content)) !== null) {
    paths.push(circleToPath(match[1], match[2], match[3]));
  }

  // Also check circle where attributes might have different order
  const circleAltRegex = /<circle[^>]*r="([^"]+)"[^>]*cx="([^"]+)"[^>]*cy="([^"]+)"/g;
  while ((match = circleAltRegex.exec(content)) !== null) {
    paths.push(circleToPath(match[2], match[3], match[1]));
  }

  return paths;
}

let generatedKotlin = `package com.click.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Authentic Solar Icon Set (Linear Style, 480 Design, CC BY 4.0).
 * Generated directly from @solar-icons/static linear SVGs.
 *
 * All icons are rendered via Compose PathParser into native ImageVectors.
 */
object SolarIcons {
`;

for (const [iconName, fileName] of Object.entries(iconMap)) {
  const filePath = path.join(baseDir, fileName);
  if (!fs.existsSync(filePath)) {
    console.error('File not found:', filePath);
    process.exit(1);
  }
  const content = fs.readFileSync(filePath, 'utf8');
  const pathDataList = parseSvg(content);

  generatedKotlin += `
    /** Solar Linear: ${iconName} (${fileName}) */
    val ${iconName}: ImageVector by lazy {
        ImageVector.Builder(
            name = "Solar.${iconName}",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
`;

  for (const d of pathDataList) {
    // Escape any quotes in path data if present
    const escaped = d.replace(/\\/g, '\\\\').replace(/"/g, '\\"');
    generatedKotlin += `            addPath(
                pathData = PathParser().parsePathString("${escaped}").toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
`;
  }

  generatedKotlin += `        }.build()
    }
`;
}

generatedKotlin += `}
`;

const targetFile = path.join(__dirname, '../app/src/main/java/com/click/icon/SolarIcons.kt');
fs.writeFileSync(targetFile, generatedKotlin, 'utf8');
console.log('Successfully generated SolarIcons.kt with', Object.keys(iconMap).length, 'authentic Solar Linear icons!');
