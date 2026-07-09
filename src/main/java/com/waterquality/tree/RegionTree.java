package com.waterquality.tree;

import com.waterquality.model.MonitoringStation;

import java.util.ArrayList;
import java.util.List;

public class RegionTree {

    private final TreeNode root = new TreeNode("All Monitoring Stations");

    public void addStation(MonitoringStation station) {
        TreeNode region = root.getOrAddChild(station.getRegion());
        TreeNode watershed = region.getOrAddChild(station.getWatershed());
        watershed.getOrAddChild(station.getStationId() + " " + station.getName());
    }

    public String toText() {
        return root.toText("");
    }

    private static class TreeNode {
        private final String name;
        private final List<TreeNode> children = new ArrayList<>();

        TreeNode(String name) {
            this.name = name;
        }

        TreeNode getOrAddChild(String childName) {
            for (TreeNode child : children) {
                if (child.name.equals(childName)) {
                    return child;
                }
            }

            TreeNode newChild = new TreeNode(childName);
            children.add(newChild);
            return newChild;
        }

        String toText(String indent) {
            String text = indent + "- " + name + System.lineSeparator();

            for (TreeNode child : children) {
                text += child.toText(indent + "  ");
            }

            return text;
        }
    }
}
