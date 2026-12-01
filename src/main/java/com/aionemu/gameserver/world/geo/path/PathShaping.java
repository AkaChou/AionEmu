package com.aionemu.gameserver.world.geo.path;

import java.util.ArrayList;
import java.util.List;

/**
 * 路径形状压缩：把原始路点序列裁剪为可直行的路点段。
 * Path shaping: trims raw waypoint sequences into straight-walkable segments.
 */
final class PathShaping {

	private static final float MAX_GROUND_GEO_SEGMENT = 49;
	private static final int MAX_GROUND_SMOOTH_LOOKAHEAD = 128;
	private static final float MAX_GROUND_HEIGHT_DEVIATION = 0.25f;

	private PathShaping() {
	}

	static List<float[]> waypoints(List<PathData.PathPoint> path, float targetX, float targetY) {
		List<float[]> candidates = new ArrayList<>(path.size());
		for (int i = 1; i < path.size(); i++) {
			PathData.PathPoint point = path.get(i);
			candidates.add(new float[] {point.x(), point.y(), point.z()});
		}
		candidates.add(new float[] {targetX, targetY, path.getLast().z()});
		return candidates;
	}

	static float[][] simplifyPath(float[] start, List<float[]> points, SegmentAllowed allowed) {
		List<float[]> result = new ArrayList<>(points.size() + 1);
		result.add(start);
		result.addAll(points);
		for (int index = 2; index < result.size();) {
			if (allowed.test(result.get(index - 2), result.get(index))) {
				result.remove(index - 1);
			} else {
				index++;
			}
		}
		for (int index = 1; index < result.size(); index++) {
			if (!allowed.test(result.get(index - 1), result.get(index))) {
				return null;
			}
		}
		result.removeFirst();
		return result.toArray(float[][]::new);
	}

	static float[][] simplifyGroundPath(float[] start, List<float[]> points, SegmentAllowed pathAllowed,
			SegmentAllowed geoAllowed) {
		// 结果最多不超过输入点数：按上界一次分配，省掉 ArrayList 从 10 开始的扩容搬移。
		// The result never exceeds the input size: allocate to that upper bound and skip ArrayList growth.
		List<float[]> result = new ArrayList<>(points.size());
		float[] from = start;
		int current = -1;
		while (current + 1 < points.size()) {
			int last = Math.min(points.size() - 1, current + MAX_GROUND_SMOOTH_LOOKAHEAD);
			int selected = -1;
			for (int candidate = last; candidate > current; candidate--) {
				float[] to = points.get(candidate);
				if (square(to[0] - from[0]) + square(to[1] - from[1]) > square(MAX_GROUND_GEO_SEGMENT)
						|| !preservesGroundHeight(from, points, current + 1, candidate)
						|| !pathAllowed.test(from, to)) {
					continue;
				}
				if (geoAllowed.test(from, to)) {
					selected = candidate;
					break;
				}
			}
			if (selected < 0) {
				int next = current + 1;
				if (!pathAllowed.test(from, points.get(next))) {
					return null;
				}
				selected = next;
			}
			from = points.get(selected);
			result.add(from);
			current = selected;
		}
		return result.toArray(float[][]::new);
	}

	static int waypointSkipIndex(float[] start, float[][] path, int lookahead, SegmentAllowed pathAllowed,
			SegmentAllowed geoAllowed) {
		int last = Math.clamp(lookahead, 0, path.length - 1);
		for (int index = last; index > 0; index--) {
			if (preservesGroundHeight(start, path, index)
					&& pathAllowed.test(start, path[index]) && geoAllowed.test(start, path[index])) {
				return index;
			}
		}
		return 0;
	}

	private static boolean preservesGroundHeight(float[] from, List<float[]> points, int first, int last) {
		float[] to = points.get(last);
		for (int index = first; index < last; index++) {
			if (!matchesGroundHeight(from, to, points.get(index))) {
				return false;
			}
		}
		return true;
	}

	private static boolean preservesGroundHeight(float[] from, float[][] points, int last) {
		float[] to = points[last];
		for (int index = 0; index < last; index++) {
			if (!matchesGroundHeight(from, to, points[index])) {
				return false;
			}
		}
		return true;
	}

	private static boolean matchesGroundHeight(float[] from, float[] to, float[] point) {
		float dx = to[0] - from[0];
		float dy = to[1] - from[1];
		float lengthSquared = dx * dx + dy * dy;
		if (lengthSquared <= 0.000001f) {
			return false;
		}
		float amount = ((point[0] - from[0]) * dx + (point[1] - from[1]) * dy) / lengthSquared;
		amount = Math.clamp(amount, 0, 1);
		float expectedZ = from[2] + (to[2] - from[2]) * amount;
		return Math.abs(point[2] - expectedZ) <= MAX_GROUND_HEIGHT_DEVIATION;
	}

	static float[][] prependWaypoint(float[] waypoint, float[][] path) {
		float[][] result = new float[path.length + 1][];
		result[0] = waypoint;
		System.arraycopy(path, 0, result, 1, path.length);
		return result;
	}

	static float[][] directGroundPath(float[] start, float[] target, SegmentAllowed allowed) {
		return simplifyPath(start, boundedGroundSegments(start, List.of(target)), allowed);
	}

	static float[][] partialGroundPath(float[] start, float[] target, SegmentAllowed allowed) {
		return square(target[0] - start[0]) + square(target[1] - start[1]) + square(target[2] - start[2]) <= 0.01f
				? null : directGroundPath(start, target, allowed);
	}

	private static List<float[]> boundedGroundSegments(float[] start, List<float[]> points) {
		List<float[]> result = new ArrayList<>(points.size());
		float[] from = start;
		for (float[] to : points) {
			float deltaX = to[0] - from[0];
			float deltaY = to[1] - from[1];
			float deltaZ = to[2] - from[2];
			int segments = Math.max(1,
					(int) Math.ceil(Math.sqrt(deltaX * deltaX + deltaY * deltaY) / MAX_GROUND_GEO_SEGMENT));
			for (int segment = 1; segment <= segments; segment++) {
				float amount = (float) segment / segments;
				result.add(new float[] {from[0] + deltaX * amount, from[1] + deltaY * amount,
						from[2] + deltaZ * amount});
			}
			from = to;
		}
		return result;
	}

	@FunctionalInterface
	interface SegmentAllowed {
		boolean test(float[] start, float[] end);
	}

	private static float square(float value) {
		return value * value;
	}
}
