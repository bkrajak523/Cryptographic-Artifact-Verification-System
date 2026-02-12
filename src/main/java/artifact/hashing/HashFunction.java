package artifact.hashing;

public interface HashFunction {

    String hash(byte[] data);

    String name();
}
