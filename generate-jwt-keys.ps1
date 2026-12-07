# Generate JWT RSA Keys for DROMOS Development
# Run this script to generate new RSA key pairs for JWT signing

$ErrorActionPreference = "Stop"

$KeysDir = ".keys"
$PrivateKeyFile = "$KeysDir\jwt-private.pem"
$PublicKeyFile = "$KeysDir\jwt-public.pem"

# Create keys directory if it doesn't exist
if (-not (Test-Path $KeysDir)) {
    New-Item -ItemType Directory -Path $KeysDir -Force | Out-Null
    Write-Host "Created directory: $KeysDir" -ForegroundColor Green
}

# Generate RSA key pair using Java
Write-Host "Generating RSA 2048-bit key pair..." -ForegroundColor Yellow

$JavaCode = @"
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.io.FileOutputStream;

public class GenerateKeys {
    public static void main(String[] args) throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();

        try (FileOutputStream fos = new FileOutputStream(".keys/jwt-private.pem")) {
            fos.write("-----BEGIN PRIVATE KEY-----\n".getBytes());
            fos.write(Base64.getEncoder().encodeToString(privateKey.getEncoded()).getBytes());
            fos.write("\n-----END PRIVATE KEY-----\n".getBytes());
        }

        try (FileOutputStream fos = new FileOutputStream(".keys/jwt-public.pem")) {
            fos.write("-----BEGIN PUBLIC KEY-----\n".getBytes());
            fos.write(Base64.getEncoder().encodeToString(publicKey.getEncoded()).getBytes());
            fos.write("\n-----END PUBLIC KEY-----\n".getBytes());
        }

        System.out.println("Keys generated successfully!");
    }
}
"@

$JavaCode | Out-File -FilePath "GenerateKeys.java" -Encoding ASCII

# Compile and run
javac GenerateKeys.java
if ($LASTEXITCODE -eq 0) {
    java GenerateKeys
    Remove-Item GenerateKeys.java -Force
    Remove-Item GenerateKeys.class -Force -ErrorAction SilentlyContinue

    Write-Host "`nKeys generated successfully!" -ForegroundColor Green
    Write-Host "Private key: $PrivateKeyFile" -ForegroundColor Cyan
    Write-Host "Public key: $PublicKeyFile" -ForegroundColor Cyan
    Write-Host "`nIMPORTANT: Never commit the private key to version control!" -ForegroundColor Red
    Write-Host "Add '$KeysDir' to .gitignore" -ForegroundColor Yellow
} else {
    Write-Host "Failed to generate keys. Ensure Java is installed and in PATH." -ForegroundColor Red
    exit 1
}
