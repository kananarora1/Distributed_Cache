import java.util.List;

/**
 * Routes a key to a node using: abs(key.hashCode()) % numberOfNodes.
 * Deterministic and stateless — the same key always maps to the same node.
 */
public class ModuloDistributionStrategy implements DistributionStrategy {

    @Override
    public CacheNode getNode(String key, List<CacheNode> nodes) {
        int index = Math.abs(key.hashCode()) % nodes.size();
        return nodes.get(index);
    }
}
